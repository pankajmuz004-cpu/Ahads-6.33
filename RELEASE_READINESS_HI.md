# AHADS 6.33 — Market Release Gate

स्थिति: **ALPHA / Prototype — सार्वजनिक बाजार लॉन्च के लिए अभी तैयार नहीं**

## वर्तमान CI स्थिति
- GitHub Actions Build #103: **SUCCESS**.
- Debug APK तथा unsigned Release APK/AAB artifacts बने हैं.
- Android applicationId Firebase registration के अनुरूप `com.ahads.app` है; Kotlin namespace `com.ahads.safety` है.
- Google Services Gradle plugin और Firebase configuration build में शामिल हैं.
- **महत्वपूर्ण:** Firebase configuration जोड़ना Firebase backend बनाना नहीं है. अभी Authentication, Firestore/Realtime Database, Cloud Functions, FCM या cloud SOS relay लागू नहीं हैं.
- Release APK/AAB अभी unsigned हैं. Owner-controlled private signing key के बिना customer-signed release नहीं बन सकती.

## अभी उपलब्ध / source-level reviewed
- User-started foreground monitoring service.
- Accelerometer movement indicator; movement खतरे या गिरने का प्रमाण नहीं है.
- न्यूनतम 5-minute Safety Check-in और alert notification/vibration.
- User-confirmed 112 dialer hand-off.
- Emergency contacts के लिए user-confirmed SMS composer hand-off.
- User-enabled monitoring को reboot/app update के बाद बहाल करने का प्रयास; Android/OEM इसे रोक सकते हैं.
- SOS में Location OFF होने पर user को Location चालू करने का निर्देश.
- Android 11+ पर SOS के समय fresh location fix का प्रयास; उपलब्ध न होने पर last-known location को stale/last-known label किया जाता है.
- SOS message में समय, location capture timestamp और accuracy label जब उपलब्ध हों.

## अभी अनुपस्थित / अप्रमाणित
- Two-phone secure pairing, mutual consent, consent revocation और authenticated message transport.
- Consent-based live location sharing / emergency relay backend.
- Firebase Authentication / database / push messaging implementation.
- Fresh GPS behavior का वास्तविक फोन पर परीक्षण; location accuracy/availability की कोई गारंटी नहीं.
- Signed customer APK/AAB और Play Store publication.
- Real-device tests across Android versions/manufacturers.
- Locked-screen/background/Doze/battery-saver/force-stop/reboot reliability tests.
- Production privacy policy, terms, security review, accessibility review, legal and Play policy review.

## Launch acceptance tests
1. Owner-controlled signing key से signed release artifact install.
2. Permission granted/denied/revoked paths सुरक्षित और स्पष्ट.
3. Minimum 5-minute check-in, safe reset और deadline recovery verified.
4. Alerts foreground, background, screen locked, Doze और battery saver में tested.
5. Monitoring stops cleanly and does not silently restart after user disables it.
6. 112 opens dialer only; SMS remains user-confirmed.
7. Fresh location timestamp/accuracy और stale/unavailable states actual phones पर verified.
8. यदि cloud/network feature जोड़ा जाए तो दोनों users की explicit consent, authentication और revocation.
9. Privacy/security, retention/deletion, legal and Google Play policy review passed.
10. Internal testing track and customer support process ready before public rollout.

कभी भी guaranteed threat detection, किसी अन्य व्यक्ति की नीयत का अनुमान, automatic emergency dispatch, covert tracking, या certified emergency protection का दावा न करें.
