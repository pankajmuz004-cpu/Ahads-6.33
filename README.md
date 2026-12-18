# Ahads-6.33
AHADS 6.33 – Human Life Anti Defence System. Android-based personal safety application with Safety Check-in, Emergency SOS (India 112), Motion Sensor Alerts, Vibration Notifications and Emergency Contact Support.


## Exact Location Sharing — Consent Required

AHADS may share a person's current/near-real-time location only when that person has installed AHADS (or uses an explicitly authorized sharing flow), signed in/paired the device, and granted Android location permission. The person must clearly see who can view their location, the sharing duration, and an always-available Stop Sharing control. Emergency sharing may be triggered by that person's SOS or configured safety workflow and must show the last location timestamp and accuracy; stale/unavailable GPS must never be presented as live. No covert tracking, number-only lookup, SIM tracking, or locating arbitrary people is permitted. Location access must be minimized, encrypted in transit, access-logged, revocable, and deleted according to a disclosed retention policy. A recipient must not be able to silently enable another person's tracking.

### Release acceptance checks for location sharing
- Verify foreground and (separately consented) background location permission flows on supported Android versions.
- Show latitude/longitude, map link, accuracy radius, and capture time; label cached location as last known.
- Test denied permission, GPS off, airplane mode, poor signal, battery saver, app force-stop, and permission revocation.
- Pair devices using a one-time invite/QR and explicit acceptance on both devices; support unpair/revoke immediately.
- Encrypt transport and avoid storing precise location longer than necessary; never log raw coordinates in analytics.
- Do not claim that arbitrary persons can be located or that emergency delivery is guaranteed.


## Police & Emergency Services Mode — phased, authorization required

AHADS is planned for three distinct use areas: (1) citizen safety, (2) police/authorized officer field support, and (3) emergency-response team coordination. The current Android prototype is **not** an official police application and does not connect to police databases, dispatch systems, CCTNS, emergency control rooms, or government identity systems.

### Proposed officer workflow (pilot only until department approval)
- Officer-controlled duty check-in and optional shift safety timer.
- Officer-initiated SOS with the officer's own consented location, timestamp, and accuracy label.
- Incident note/report draft with time, place, category, and optional citizen-submitted attachments.
- Team coordination only between verified, authorized accounts; role-based access, audit logs, encryption, retention limits, and revocation are mandatory.
- Citizen location is shared only through an explicit, visible consent flow or a legally authorized official process. No phone-number lookup, covert tracking, SIM tracking, or unrestricted person search.
- Any production integration with police systems requires written departmental authorization, security review, applicable legal review, and approved APIs.

### Release boundary
The current build does not implement officer identity verification, dispatch integration, multi-device live location relay, cloud incident storage, or an authorized police backend. These must not be advertised as available features. A local prototype or demo screen is not proof of official adoption.

## Current safety handoff behavior
SOS prepares a message in the phone's SMS application for the user to review and send. AHADS does not silently send SMS. The location included, when available, is explicitly marked as the **last known location**, with capture time and approximate accuracy; it is not guaranteed to be fresh/live. The 112 button opens the dialer and the user places the call.
