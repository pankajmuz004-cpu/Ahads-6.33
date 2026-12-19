# AHADS 6.33 — सुरक्षित release signing (हिंदी)

यह प्रक्रिया customer APK/AAB पर owner-controlled upload key से हस्ताक्षर करने के लिए है। Private key और passwords कभी chat, source code, ZIP, issue या public repository में न डालें।

## GitHub Actions में आवश्यक secrets

Repository → Settings → Secrets and variables → Actions → New repository secret में ये चार secrets जोड़ें:

- `AHADS_KEYSTORE_BASE64`: PKCS#12 keystore की Base64 सामग्री
- `AHADS_KEYSTORE_PASSWORD`: keystore password
- `AHADS_KEY_ALIAS`: key alias
- `AHADS_KEY_PASSWORD`: key password

Workflow इन चारों secrets के बिना केवल unsigned candidates बनाता है। चारों उपलब्ध होने पर APK को Android apksigner से sign/verify और AAB को jarsigner से sign/verify करके अलग `AHADS-6.33-signed-customer-release` artifact बनाता है।

## Keystore सुरक्षा

- Keystore owner के अपने सुरक्षित device/storage में बनाएँ और कम-से-कम दो सुरक्षित offline backups रखें।
- Password manager में passwords रखें; इन्हें GitHub secret fields में स्वयं भरें।
- Keystore या password किसी व्यक्ति/chat को न भेजें।
- Android Play App Signing चुनने पर Google की app-signing key और आपकी upload key की भूमिका अलग होती है। Upload key खोने पर Play Console की official upload-key reset प्रक्रिया अपनानी पड़ सकती है।
- एक ही applicationId/package name और signing identity future updates के लिए लगातार रखें।

## Release से पहले अनिवार्य परीक्षण

Build pass होना सुरक्षा प्रमाण नहीं है। वास्तविक Android फोन पर permissions, GPS fresh/last-known labels, SMS composer confirmation, 112 dialer handoff, 5-minute check-in, screen lock, background/Doze, battery saver, reboot, notification denial और emergency contacts परीक्षण करें। Secure two-phone pairing/backend अभी उपलब्ध नहीं है; इसे उपलब्ध feature बताकर प्रचार न करें।

अभी Play Store पर public release तभी करें जब signed AAB, privacy policy, store listing, data-safety declarations, policy review और Google Play testing/review पूरी हो।
