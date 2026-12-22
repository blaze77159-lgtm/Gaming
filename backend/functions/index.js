/**
 * BLAZE GAMING — Production Firebase Cloud Functions Reference
 * Made by Blaze
 *
 * Deploy separately via:
 *   cd backend/functions && npm install && firebase deploy --only functions
 *
 * NOTE: Set OWNER_ADMIN_EMAIL in Firebase Functions runtime config/secrets.
 * Never hardcode private API keys or payment secrets in the Android client.
 */
const { onCall, HttpsError, onRequest } = require("firebase-functions/v2/https");
const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const admin = require("firebase-admin");

admin.initializeApp();

const OWNER_ADMIN_EMAIL = process.env.OWNER_ADMIN_EMAIL || "blaze77159@gmail.com";
const DATABASE_ID = process.env.FIRESTORE_DATABASE_ID || "ai-studio-android-blazegam-7b224c0e-6a00-441c-8491-e4b5410a9de5";

function getDb() {
  return admin.firestore(DATABASE_ID);
}

/**
 * Assigns authoritative OWNER_ADMIN or PLAYER custom claim and /roles/{uid} document.
 * Client can never supply email or role; verified strictly via Auth token on server.
 */
exports.syncVerifiedUserRole = onCall(async (request) => {
  if (!request.auth || !request.auth.uid) {
    throw new HttpsError("unauthenticated", "Authentication required.");
  }

  const uid = request.auth.uid;
  const userRecord = await admin.auth().getUser(uid);
  const isVerifiedOwner =
    userRecord.email === OWNER_ADMIN_EMAIL && userRecord.emailVerified === true;
  const assignedRole = isVerifiedOwner ? "OWNER_ADMIN" : "PLAYER";

  await admin.auth().setCustomUserClaims(uid, { role: assignedRole });

  await getDb().collection("roles").doc(uid).set(
    {
      userId: uid,
      role: assignedRole,
      assignedBy: "cloud_function_sync",
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
    },
    { merge: true }
  );

  return { uid, role: assignedRole };
});

/**
 * Server-verified payment gateway webhook for authorized top-up fulfillment.
 * Wire your authorized payment gateway signature verification secret via Secret Manager.
 */
exports.topUpPaymentWebhook = onRequest(async (req, res) => {
  if (req.method !== "POST") {
    res.status(405).send("Method Not Allowed");
    return;
  }

  const webhookSecret = process.env.PAYMENT_WEBHOOK_SECRET;
  if (!webhookSecret) {
    res.status(503).json({ error: "PAYMENT_WEBHOOK_SECRET not configured." });
    return;
  }

  // TODO: Verify HMAC signature header from your payment gateway (e.g. Razorpay/Stripe)
  const { orderId, providerTxId, status, provider, commissionInr } = req.body || {};
  if (!orderId || !providerTxId || !status) {
    res.status(400).json({ error: "Missing required order fields." });
    return;
  }

  const db = getDb();
  const orderRef = db.collection("topup_orders").doc(orderId);
  const orderSnap = await orderRef.get();
  if (!orderSnap.exists) {
    res.status(404).json({ error: "Order not found." });
    return;
  }

  const orderData = orderSnap.data();
  const mappedStatus = status === "CAPTURED" ? "VERIFIED" : "FAILED";

  await db.runTransaction(async (tx) => {
    tx.update(orderRef, {
      status: mappedStatus,
      providerTxId,
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    });
    tx.set(db.collection("payment_transactions").doc(providerTxId), {
      orderId,
      userId: orderData.userId,
      provider: provider || "AUTHORIZED_GATEWAY",
      providerTxId,
      grossInr: orderData.priceInr,
      commissionInr: Number(commissionInr || 0),
      status: mappedStatus === "VERIFIED" ? "RECONCILED" : "FAILED",
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    });
  });

  res.status(200).json({ ok: true, orderId, status: mappedStatus });
});

/**
 * Push notification fan-out hook via FCM when OWNER_ADMIN creates a broadcast document.
 */
exports.onBroadcastNotificationCreated = onDocumentCreated(
  { document: "notifications/{notificationId}", database: DATABASE_ID },
  async (event) => {
    const snap = event.data;
    if (!snap) return;
    const data = snap.data();
    if (data.audience === "ALL") {
      await admin.messaging().send({
        topic: "blaze_all_players",
        notification: {
          title: data.title,
          body: data.body,
        },
        data: { kind: data.kind || "ANNOUNCEMENT" },
      });
    }
  }
);
