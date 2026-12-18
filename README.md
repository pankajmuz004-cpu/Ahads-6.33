# AHADS 6.33
**Human Life Anti Defence System — Life Decision Intelligence**

Android personal-safety prototype with Safety Check-in, motion indicator, user-confirmed SOS hand-off, and emergency-contact support.

## Current handover status
This repository contains a working Android **debug-build pipeline**, not a market-approved safety product. GitHub Actions run #59 compiled the current Android/Kotlin source successfully; verify the final run and artifact status in [GitHub Actions](https://github.com/pankajmuz004-cpu/Ahads-6.33/actions).

### Current behavior
- Safety Check-in enforces a minimum 5-minute timer.
- User-enabled foreground monitoring can show notifications/vibration and record motion indicators where supported.
- Motion is not proof of danger and does not automatically call 112 or send SMS.
- The 112 action opens the phone dialer; the user places the call.
- SOS prepares an SMS in the phone's messaging app; the user reviews and presses Send.
- If Location is off, the app can open Android Location Settings.
- Android 11+ attempts a fresh location fix during SOS. If it cannot obtain one, any cached location is labelled last-known, with capture time/accuracy; Android 8–10 currently uses last-known location only.
- Location sharing is not guaranteed and must not be described as live unless a fresh fix is actually obtained.

## Not yet available
Secure two-phone pairing, mutual consent/revocation, authenticated location relay/backend, signed customer release APK/AAB, Play Store publication, physical-device reliability testing, and production privacy/security/legal review are not complete.

## Privacy and safety boundary
No covert tracking, phone-number-only location lookup, SIM tracking, or locating arbitrary people. A second device must have AHADS installed, be paired with explicit acceptance by both people, and grant its own permissions before any sharing feature can be enabled. The present prototype does not yet implement that secure network.

Never claim guaranteed threat detection, prediction of another person's intentions, automatic emergency dispatch, or certified protection.
