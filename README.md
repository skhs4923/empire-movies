# Empire Movies (Android)

Native Kotlin + Jetpack Compose + Material 3 + Media3/ExoPlayer Android companion to `skhs4923/empire-movies-web`.

## Features
- Public-domain & Creative Commons streaming via Internet Archive API & Blender Open Movies (zero DRM bypass).
- Media3/ExoPlayer supporting MP4, HLS, DASH, SRT/WebVTT subtitles, mirror auto-fallback, playback speed, ±10s skip, rotation, and resume state.
- YouTube IFrame WebView fallback for trailers and legal CC embeds.
- Firebase Auth + Firestore cross-device sync (shared project `empire-movies-4923`).
- In-app update checker via GitHub Releases API (`releases/download/vX.Y.Z/EmpireMovies-vX.Y.Z.apk`).

## Signing & CI Release (`.github/workflows/release-apk.yml`)
Configure GitHub Secrets before tagging `vX.Y.Z`:
- `ANDROID_DEBUG_KEYSTORE_BASE64`: permanent PKCS12 keystore (alias `androiddebugkey`, pass `android`)
- `GOOGLE_SERVICES_JSON_BASE64`: base64 or raw JSON of `app/google-services.json` from Firebase Console (`empire-movies-4923`)

Register the keystore SHA-1 fingerprint in Firebase Console for Google Sign-In and seamless in-place APK updates.
