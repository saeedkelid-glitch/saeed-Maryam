# saeed Maryam — v0.3

An English-only, pink and white, two-account messaging PWA. No games, public registration, advertisements, or social feed.

## Preview
Open `index.html` in a browser and choose **Try the preview**. The preview uses fictional sample messages, stores them only in memory, and never sends them to a server. File previews and local voice recording are available where the browser supports them.

## Live setup (database deployed; accounts and web hosting pending)
1. The dedicated project `gbqifbzkazycbrdpfjdy` has been created; do not reuse the B1 OTP database. Disable public signups in Authentication settings; create two email/password accounts manually, and confirm them as appropriate. Do not share passwords in chat or commit them to source control.
2. The schema and home migration are already applied (with an additional sender index). Do not rerun them on the existing project. Insert exactly the two account UUIDs into `sm_members` using the commented statement. Verify access as both members and as a third, unauthorized account; test anonymous access and storage policies too.
3. `CONFIG.url` and `CONFIG.key` are configured with the project HTTPS URL and publishable key. Never use a service-role key. Deploy the directory to an HTTPS static host. Update the service worker cache name on releases.
4. Open the hosted app in Safari on iPhone 13 and use Share > Add to Home Screen; on Android, use Chrome's Install app/Add to Home Screen. Both use the same live backend. The two users sign in with their own credentials and enter the same strong, randomly generated shared encryption phrase, exchanged privately outside the app. Keep a safe offline copy. No recovery mechanism is implemented.

## Implemented in source
- Two-user allowlist and RLS policies; no client registration.
- Authenticated message polling, send, reply, edit and delete own messages; last-seen and read status; search within the latest 200 messages.
- Encrypted file upload/download and voice notes, 8 MiB per attachment. AES-GCM with unique random IVs and PBKDF2-SHA256 (600,000 iterations), with message/file context bound as additional authenticated data. Shared-phrase design has no forward secrecy, no independent security audit, and does not hide sender/timestamps/traffic metadata from the server. A compromised web host can modify client code; use trusted hosting. Do not rely on this prototype for sensitive communications before a security review.
- Sign out clears in-memory credentials and attachment URLs; no credentials or decrypted messages are persisted by the app. The service worker caches the app shell only. Browser/OS may retain downloads or other copies. Deleting a message cannot revoke copies; attachment cleanup is best effort.

## Not implemented or verified
- Live database and storage policies are deployed. RLS is enabled on all four app tables; storage bucket is private. No security advisor lints were returned. No real two-device test has been performed; authorized accounts and HTTPS hosting are pending.
- Voice/video calls, TURN relay, background push notifications, biometric app lock, and native Android APK are not implemented. Call buttons explicitly show their unavailable state. This is a PWA source build, not an APK or an App Store package.
- Polling runs while the app is open; background delivery is not supported. The first release needs a pagination strategy, upload cleanup, and rate limits before production use.

## Local verification
JavaScript syntax checks passed. Chromium mobile-size DOM test passed preview entry, text send, search, reply, edit, delete, image attachment, media gallery, unavailable-call notice, and exit. Local file/HTTP navigation was blocked by the test environment; the DOM test used injected HTML. PWA installation, microphone permission, and actual network operations remain unverified.

## Home in v0.3
Home opens after sign-in. Set a real relationship date from Home or Settings; no actual date is assumed. The counter uses local calendar dates and counts elapsed days (start day = 0). Both users can set the shared date; latest server-stamped valid date wins. Each partner can share one current mood; quick emojis are sent as chat messages. Home data is encrypted with the existing shared phrase and stored in the dedicated sm_home table in live mode. Preview date and moods are in memory only. The Home SQL has been applied to the dedicated project.

V0.2 Chromium DOM smoke test passed: Home opens, date entry and day count, mood selection, quick emoji in chat, return to Home, and Settings date value. No JavaScript errors observed.

## Build and hosting
The GitHub Actions workflow builds a debug Android WebView APK with bundled web assets and a separate GitHub Pages PWA. Enable Pages > Source > GitHub Actions in repository settings. The Android APK is a test build, not a production-signed release. Voice recording and file picking require on-device verification; arbitrary blob downloads in Android WebView are not implemented. Calls and push notifications remain unavailable. Do not use for sensitive communications until reviewed.


## v0.4
Private authenticated WebSocket signals trigger encrypted REST synchronization, with polling fallback. Both users must agree on one strong phrase before the first updated login, which initializes an encrypted verifier. Earlier messages encrypted with other phrases are not changed. Update both clients. Debug APK signatures can differ between builds.


## v0.5
Device-local remembered session uses IndexedDB and a non-extractable CryptoKey; no plaintext password or phrase is saved. Sign out removes the saved session. Web Push for installed iOS/Android web apps requires user permission in Settings. Android APK provides local alerts only while its WebView remains active in memory; reliable closed-app native delivery requires FCM setup. Web Push sends generic notifications, not message content or mood value. Photo saving via native MediaStore or browser share/download. Push service is deployed separately; real device testing required.


## v0.6
Encrypted memories, reactions, shared pins, profile photos, heartbeat/love effects, typing, blue read ticks, local chat backgrounds, one-time location sharing, decoded audio waveform, server scheduled text delivery (cron once per minute; no scheduled push yet), direct WebRTC voice/video calls (both apps open; STUN only, no TURN), optional local platform authentication lock (Android biometric/device credential; web WebAuthn platform credential where supported; not hardware-bound message key storage). All require real-device testing. Android closed-app push still requires FCM. No old messages deleted.
