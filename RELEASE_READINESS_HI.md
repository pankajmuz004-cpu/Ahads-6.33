# AHADS 6.33 — Market Release Gate

स्थिति: **ALPHA / Prototype — सार्वजनिक बाजार लॉन्च के लिए तैयार नहीं**

## इस repository में मौजूद
- Android source project और GitHub Actions debug APK workflow.
- User-started foreground monitoring service.
- Accelerometer motion indicator (खतरे/गिरने का प्रमाण नहीं).
- न्यूनतम 5-minute Safety Check-in और alert notification/vibration.
- User-confirmed 112 dialer hand-off.
- Emergency contacts के लिए user-confirmed SMS composer hand-off.
- Explicitly user-enabled monitoring को reboot/app update के बाद बहाल करने का प्रयास; saved deadline resume करने का प्रयास.
- Unauthenticated BLE beacon scan हटा दिया गया है; secure pairing बनने तक BLE permissions भी हटाई गई हैं.

## अभी अनुपस्थित / अप्रमाणित
- Two-phone secure pairing, mutual consent, consent revocation और authenticated message transport.
- Fresh GPS location acquisition और consent-based live location sharing.
- Reliable backend/relay, account/device identity, abuse prevention, encryption/key lifecycle and deletion controls.
- Signed customer APK/AAB and Play Store publication.
- Real-device tests across Android versions/manufacturers.
- Locked-screen/background/Doze/battery-saver/force-stop/reboot reliability tests.
- Production privacy policy, terms, security review, accessibility review, legal and Play policy review.
- Customer support, crash reporting, pricing/subscription and incident response operations.

## Launch acceptance tests
1. Clean release build and signed artifact installs on supported Android versions.
2. Permission granted/denied/revoked paths behave safely and clearly.
3. Minimum 5-minute check-in, safe reset and deadline recovery verified.
4. Alerts tested while foreground, background, screen locked, Doze and battery saver.
5. Monitoring stops cleanly and does not silently restart after user disables it.
6. 112 opens dialer only; SMS remains user-confirmed.
7. Phone-to-phone pairing requires both users' explicit consent, authenticates each peer, supports revocation and does not expose location to strangers.
8. Fresh location timestamp/accuracy and stale/unavailable states are shown honestly.
9. Privacy/security, data retention, deletion, legal and Google Play policy review passed.
10. Internal testing track and customer support process ready before public rollout.

Never advertise guaranteed threat detection, prediction of another person's intentions, automatic emergency dispatch, or certified emergency protection.
