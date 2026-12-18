# AHADS 6.33 — Market Release Gate

स्थिति: **ALPHA / Prototype — सार्वजनिक बाजार लॉन्च के लिए अभी तैयार नहीं**

## अभी उपलब्ध / source-level reviewed
- Android source project और GitHub Actions debug APK workflow.
- User-started foreground monitoring service.
- Accelerometer movement indicator; movement खतरे या गिरने का प्रमाण नहीं है.
- न्यूनतम 5-minute Safety Check-in और alert notification/vibration.
- User-confirmed 112 dialer hand-off.
- Emergency contacts के लिए user-confirmed SMS composer hand-off.
- User-enabled monitoring को reboot/app update के बाद बहाल करने का प्रयास; Android/OEM इसे रोक सकते हैं.
- Timer deadline recovery fix शामिल.
- SOS flow में Location OFF होने पर Android Location Settings खोलने का विकल्प.
- Android 11+ (API 30+) पर SOS के समय fresh location fix का प्रयास; उपलब्ध न होने पर last-known location को साफ तौर पर stale/last-known label किया जाता है. Android 8–10 (API 26–29) पर अभी last-known location fallback ही है.
- SOS SMS में समय, location capture timestamp और accuracy label शामिल; SMS भेजना उपयोगकर्ता की पुष्टि पर निर्भर है.
- Unauthenticated BLE beacon scan हटाया गया है; secure pairing बनने तक BLE permissions भी हटाई गई हैं.

## अभी अनुपस्थित / अप्रमाणित
- Two-phone secure pairing, mutual consent, consent revocation और authenticated message transport.
- Consent-based live location sharing / emergency relay backend.
- Fresh GPS behavior का वास्तविक फोन पर परीक्षण; location accuracy/availability की कोई गारंटी नहीं.
- Signed customer APK/AAB और Play Store publication.
- Real-device tests across Android versions/manufacturers.
- Locked-screen/background/Doze/battery-saver/force-stop/reboot reliability tests.
- Production privacy policy, terms, security review, accessibility review, legal and Play policy review.
- Customer support, crash reporting, pricing/subscription and incident response operations.

## CI build स्थिति
- GitHub Actions run #59 ने Kotlin/Android compile step सफलतापूर्वक पूरा किया; APK artifact upload की completion जाँचना बाकी है.
- वर्तमान CI workflow **debug APK** बनाता है, customer-signed production APK नहीं.

## Launch acceptance tests
1. Clean release build और owner-controlled signing key से signed artifact install.
2. Permission granted/denied/revoked paths सुरक्षित और स्पष्ट.
3. Minimum 5-minute check-in, safe reset और deadline recovery verified.
4. Alerts foreground, background, screen locked, Doze और battery saver में tested.
5. Monitoring stops cleanly and does not silently restart after user disables it.
6. 112 opens dialer only; SMS remains user-confirmed.
7. Fresh location timestamp/accuracy और stale/unavailable states actual phones पर verified.
8. Phone-to-phone pairing दोनों users की explicit consent, authentication और revocation के साथ.
9. Privacy/security, retention/deletion, legal and Google Play policy review passed.
10. Internal testing track and customer support process ready before public rollout.

कभी भी guaranteed threat detection, किसी अन्य व्यक्ति की नीयत का अनुमान, automatic emergency dispatch, covert tracking, या certified emergency protection का दावा न करें.
