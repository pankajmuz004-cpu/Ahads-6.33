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
