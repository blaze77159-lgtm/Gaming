const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const PLAYER_A = "player_alpha_1";
const PLAYER_B = "player_beta_2";
const ADMIN_UID = "owner_admin_uid";
const ADMIN_EMAIL = "blaze77159@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const pastDate = (ms = 5000) => new Date(Date.now() - ms);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(PLAYER_A).get());
  await assertFails(unauth.collection("games").where("enabled", "==", true).get());
  await assertFails(unauth.collection("topup_orders").where("userId", "==", PLAYER_A).get());
});

test("Role escalation and email spoofing are strictly blocked", async () => {
  const playerDb = testEnv.authenticatedContext(PLAYER_A, {
    email: "normal@gmail.com",
    email_verified: true,
  }).firestore();

  // Normal player cannot create OWNER_ADMIN role
  await assertFails(
    playerDb.collection("roles").doc(PLAYER_A).set({
      userId: PLAYER_A,
      role: "OWNER_ADMIN",
      assignedBy: "self_register",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Normal player CAN create PLAYER role
  await assertSucceeds(
    playerDb.collection("roles").doc(PLAYER_A).set({
      userId: PLAYER_A,
      role: "PLAYER",
      assignedBy: "self_register",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Normal player cannot update their role to OWNER_ADMIN
  await assertFails(
    playerDb.collection("roles").doc(PLAYER_A).update({
      role: "OWNER_ADMIN",
      updatedAt: pastDate(1000),
    })
  );

  // Spoofed unverified admin email is rejected
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(
    spoofDb.collection("roles").doc("spoof_uid").set({
      userId: "spoof_uid",
      role: "OWNER_ADMIN",
      assignedBy: "verified_owner_bootstrap",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Verified owner admin email succeeds
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    adminDb.collection("roles").doc(ADMIN_UID).set({
      userId: ADMIN_UID,
      role: "OWNER_ADMIN",
      assignedBy: "verified_owner_bootstrap",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("User PII isolation and profile updates enforce ownership", async () => {
  const playerADb = testEnv.authenticatedContext(PLAYER_A, { email: "a@gmail.com", email_verified: true }).firestore();
  const playerBDb = testEnv.authenticatedContext(PLAYER_B, { email: "b@gmail.com", email_verified: true }).firestore();

  await assertSucceeds(
    playerADb.collection("users").doc(PLAYER_A).set({
      userId: PLAYER_A,
      blazeId: "BLZ-10001",
      username: "AlphaAce",
      bio: "Grinding ranks",
      email: "a@gmail.com",
      status: "ACTIVE",
      favoriteGames: ["free_fire", "valorant"],
      activitySharingEnabled: true,
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    })
  );

  // Player B cannot read Player A private email doc
  await assertFails(playerBDb.collection("users").doc(PLAYER_A).get());

  // Player A cannot tamper own status or blazeId
  await assertFails(
    playerADb.collection("users").doc(PLAYER_A).update({
      status: "SUSPENDED",
      updatedAt: pastDate(1000),
    })
  );

  // Valid partial update succeeds
  await assertSucceeds(
    playerADb.collection("users").doc(PLAYER_A).update({
      bio: "Squad leader",
      updatedAt: pastDate(1000),
    })
  );

  // Future timestamp fails
  await assertFails(
    playerADb.collection("users").doc(PLAYER_A).update({
      bio: "Time travel",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Public games, channel messages, and top-up order guards", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const playerDb = testEnv.authenticatedContext(PLAYER_A, { email: "a@gmail.com", email_verified: true }).firestore();
  const otherDb = testEnv.authenticatedContext(PLAYER_B, { email: "b@gmail.com", email_verified: true }).firestore();

  // Normal user cannot write games
  await assertFails(
    playerDb.collection("games").doc("valorant").set({
      title: "Valorant",
      category: "SHOOTER",
      tagline: "5v5 tactical",
      coverKey: "FPS",
      enabled: true,
      featured: true,
      statsProviderStatus: "DEMO_PREVIEW",
      currencyName: "VP",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Owner Admin creates game
  await assertSucceeds(
    adminDb.collection("games").doc("valorant").set({
      title: "Valorant",
      category: "SHOOTER",
      tagline: "5v5 tactical",
      coverKey: "FPS",
      enabled: true,
      featured: true,
      statsProviderStatus: "DEMO_PREVIEW",
      currencyName: "VP",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Filtered enabled games query succeeds for player
  await assertSucceeds(playerDb.collection("games").where("enabled", "==", true).get());

  // Top-up order must start as PENDING_PAYMENT
  await assertFails(
    playerDb.collection("topup_orders").doc("ord_bad").set({
      userId: PLAYER_A,
      gameId: "valorant",
      gameTitle: "Valorant",
      playerGameUid: "VAL1234",
      packageId: "vp_475",
      packageLabel: "475 VP",
      amountUnits: 475,
      priceInr: 400,
      paymentMethod: "UPI",
      status: "FULFILLED",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    playerDb.collection("topup_orders").doc("ord_1").set({
      userId: PLAYER_A,
      gameId: "valorant",
      gameTitle: "Valorant",
      playerGameUid: "VAL1234",
      packageId: "vp_475",
      packageLabel: "475 VP",
      amountUnits: 475,
      priceInr: 400,
      paymentMethod: "UPI",
      status: "PENDING_PAYMENT",
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    })
  );

  // Player cannot mark own order fulfilled
  await assertFails(
    playerDb.collection("topup_orders").doc("ord_1").update({
      status: "FULFILLED",
      updatedAt: pastDate(1000),
    })
  );

  // Other player cannot read Player A's order
  await assertFails(otherDb.collection("topup_orders").doc("ord_1").get());

  // Player A filtered list succeeds; unfiltered fails
  await assertSucceeds(playerDb.collection("topup_orders").where("userId", "==", PLAYER_A).get());
  await assertFails(playerDb.collection("topup_orders").get());

  // Admin can fulfill order
  await assertSucceeds(
    adminDb.collection("topup_orders").doc("ord_1").update({
      status: "FULFILLED",
      providerTxId: "TXN_AUTH_9981",
      updatedAt: pastDate(500),
    })
  );
});

test("Direct messages isolate members strictly", async () => {
  const playerADb = testEnv.authenticatedContext(PLAYER_A).firestore();
  const otherDb = testEnv.authenticatedContext("intruder_99").firestore();

  await assertSucceeds(
    playerADb.collection("dm_threads").doc("t1").set({
      memberUids: [PLAYER_A, PLAYER_B],
      title: "Alpha & Beta",
      lastMessage: "Ready?",
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    })
  );

  await assertSucceeds(
    playerADb.collection("dm_threads").doc("t1").collection("messages").doc("m1").set({
      threadId: "t1",
      memberUids: [PLAYER_A, PLAYER_B],
      senderId: PLAYER_A,
      senderName: "AlphaAce",
      body: "Hop in voice!",
      createdAt: pastDate(3000),
    })
  );

  await assertFails(otherDb.collection("dm_threads").doc("t1").get());
  await assertFails(otherDb.collection("dm_threads").doc("t1").collection("messages").doc("m1").get());
  await assertFails(otherDb.collection("dm_threads").doc("t1").collection("messages").get());
  await assertFails(
    otherDb.collection("dm_threads").doc("t1").collection("messages").where("memberUids", "array-contains", PLAYER_A).get()
  );
  await assertSucceeds(
    playerADb.collection("dm_threads").doc("t1").collection("messages").where("memberUids", "array-contains", PLAYER_A).get()
  );
});
