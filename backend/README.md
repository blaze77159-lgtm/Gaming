# BLAZE GAMING — Backend & Deployment Guide
*Made by Blaze — Play Together. Connect Everywhere.*

## Provisioned in This Environment
- **Cloud Firestore (Enterprise Edition)** using the named database ID in `app/src/main/res/values/firebase_applet_config.xml`.
- **Firebase Authentication** with **Google Sign-In** (Jetpack Credential Manager).
- **Hardened Firestore Security Rules** (`firestore.rules`) protecting all 17 collections and isolating PII (`users` vs `public_players`, `dm_threads/*/messages`).

## OWNER_ADMIN Security Architecture
- Owner account email: `blaze77159@gmail.com`
- Enforced server-side in `firestore.rules` via `request.auth.token.email_verified == true` **and** the authoritative `/roles/{uid}` document.
- Normal players can only ever register as `PLAYER` and cannot modify their own role or access admin queries/screens.
- For production custom-claim enforcement, deploy `backend/functions/index.js` (`syncVerifiedUserRole`).

## Optional Console Configuration for Extended Features
Because this environment provisions Firestore & Google Sign-In automatically, enable these optional services directly in the Firebase Console / your backend when launching publicly:
1. **Additional Auth Providers**: Email/Password, Phone OTP, and Facebook OAuth (Authentication → Sign-in method).
2. **Firebase Cloud Messaging (FCM)**: Required for background push delivery using `onBroadcastNotificationCreated`.
3. **Firebase Storage**: For user-uploaded profile pictures and chat media attachments.
4. **WebRTC Media Relay (STUN/TURN / LiveKit / Agora)**: Voice & video room signaling is live in Firestore (`/calls/{callId}`). Connect your managed RTC token server to transmit live audio/video media streams.
5. **Authorized Top-Up Provider & Payment Gateway**: Configure `PAYMENT_WEBHOOK_SECRET` in Secret Manager and wire `topUpPaymentWebhook` to your authorized payment gateway and publisher reseller API. Never request game passwords or OTPs.
6. **Verified Game Stats APIs**: Connect official publisher APIs server-side to upgrade `statsProviderStatus` from `DEMO_PREVIEW` / `UNAVAILABLE` to `VERIFIED_API`.

## Build Instructions
```bash
# Verify Firestore Security Rules locally
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js

# Compile Android Debug APK
./gradlew :app:assembleDebug
```
