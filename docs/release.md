# Signed installation candidate

RC1 passed CI run 47984431477. A device blocked its debug APK through Google Play Protect. Do not disable or bypass protection. A release signature provides developer identity and update continuity, not a safety guarantee or a guarantee that Google will permit installation.

## One-time owner setup
On a trusted computer with Java installed, create a permanent private signing key:

    keytool -genkeypair -keystore poker-release.p12 -storetype PKCS12 -alias poker -keyalg RSA -keysize 3072 -validity 10000

Keep a protected offline copy. Never commit the key or passwords. Encode the keystore as base64 locally and add it as the GitHub Actions repository secret RELEASE_KEYSTORE_BASE64. Add RELEASE_STORE_PASSWORD, RELEASE_KEY_ALIAS (poker), RELEASE_KEY_PASSWORD. For PKCS12 use the same password for store and key. Base64 is not encryption. Restrict repository write access. Do not send secrets in chat.

Run Actions > Signed Android release > Run workflow on main. Successful artifact contains signed APK, signature verification, permission listing and SHA256SUMS. Inspect permissions and verify fingerprint/checksum against trusted values. Submit for Google Play Protect review if blocked; Google Play internal testing is another distribution route, subject to account and policy requirements.

## Data migration
Debug and release signatures normally differ. Android will not update one with the other. Export and verify the archive using the old app before any uninstall; install the approved signed release and restore. Do not uninstall the old app until a backup is confirmed. Preserve the same release key for all subsequent updates.

## Scope
This is 1.0 RC2, not a final accepted release. Automated tests and release signing do not establish device security or runtime compatibility. Physical device checks and Google review remain outstanding. Continuous screen capture, live advice, full visual card detection and LLM integration are not implemented.
