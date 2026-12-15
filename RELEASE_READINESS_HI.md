# AHADS 6.33 — Market Release Gate

स्थिति: **ALPHA — सार्वजनिक बाजार लॉन्च के लिए अभी तैयार नहीं**

## अभी मौजूद
- Android source project.
- User-started foreground monitoring service.
- Accelerometer signal logging (not threat/fall proof).
- Minimum 5-minute check-in timer and vibration/notification alert.
- BLE scan for a compatible device advertising a name beginning `AHADS-SOS`.
- User-confirmed 112 dialer and SMS composer hand-off.
- GitHub Actions cloud workflow for a debug APK build.

## अभी अनुपस्थित / अप्रमाणित
- Signed release APK/AAB and Play Store publication.
- GPS location acquisition/sharing.
- Compatible BLE beacon hardware and interoperability tests.
- Real-device tests across Android versions and manufacturers.
- Locked-screen/background/reboot/battery-saver reliability tests.
- Security, privacy, accessibility, consent, data retention and legal review.
- Customer support, crash reporting, terms, privacy policy and pricing/subscription operations.

## Launch acceptance tests
1. Clean cloud build succeeds and artifact installs.
2. Notification permission denied/granted paths behave safely.
3. Check-in minimum 5 minutes enforced; safe response resets timer correctly.
4. Alert arrives while app visible, backgrounded, screen locked and after battery saver conditions are documented.
5. Stop monitoring reliably unregisters sensors and BLE scan.
6. SOS opens dialer only; SMS remains user-confirmed.
7. GPS behavior is implemented, permission-gated and tested before advertising any location feature.
8. Privacy/security and Google Play policy review passed.
9. Signed AAB generated and internal testing track approved before public rollout.

Never advertise guaranteed threat detection, prediction of another person's intentions, or certified emergency protection.
