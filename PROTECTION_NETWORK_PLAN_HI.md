# AHADS 6.33 — सुरक्षित Protection Network योजना

स्थिति: डिजाइन/implementation specification; यह दस्तावेज़ स्वयं network को सक्रिय नहीं करता।

## उद्देश्य
दो या अधिक AHADS उपयोगकर्ता केवल आपसी स्पष्ट सहमति से emergency check-in और चुनी हुई location साझा कर सकें। किसी अनजान फोन को खोजने, track करने या उसकी गतिविधि पढ़ने की सुविधा नहीं होगी।

## उपयोगकर्ता प्रवाह
1. उपयोगकर्ता A ऐप में "विश्वसनीय संपर्क जोड़ें" चुनता है। ऐप एक single-use pairing code बनाता है जिसकी अवधि 10 मिनट है।
2. उपयोगकर्ता B अपने AHADS ऐप में code डालता है और A का सीमित परिचय देखता है।
3. B अलग से "अनुमति दें" दबाता है। A भी pairing request स्वीकार करता है। दोनों की स्वीकृति के बिना pairing नहीं बनेगी।
4. दोनों को sharing status, साझा होने वाला data और last update time दिखाई देगा।
5. कोई भी उपयोगकर्ता किसी भी समय "साझा करना बंद करें" चुन सकता है। Revocation के बाद नया data भेजना तुरंत बंद होना चाहिए।
6. Emergency event में केवल चुने हुए trusted contacts को event ID, timestamp, event type और उपयोगकर्ता द्वारा अनुमत location भेजी जाएगी। SMS/call अपने-आप नहीं होंगे।

## Backend सुरक्षा आवश्यकताएँ
- Firebase Authentication (या समान authenticated identity provider); anonymous unauthenticated writes निषिद्ध।
- Firestore/Realtime Database rules में हर read/write पर authenticated UID और active mutual pairing जाँची जाए।
- Pairing code random, single-use, short-lived, rate-limited और server-side hashed हो; plain code को logs में न रखें।
- Pairing document में दोनों UID, consent timestamps, consent scopes, createdAt, expiresAt और revokedAt रखें।
- Location documents केवल paired recipients पढ़ सकें; owner और recipient के अलावा किसी को access न मिले।
- Location data को न्यूनतम रखें: latitude/longitude, accuracy, capturedAt, expiresAt. पुराना data स्वतः expire/delete हो।
- TLS transport; sensitive location को logs, analytics और crash reports में न डालें।
- Cloud Functions/server-side validation से pairing और emergency event transitions नियंत्रित हों। Client को मनमाने UID के नाम पर write करने की अनुमति न हो।
- Abuse protection: pairing attempt throttling, event rate limits, audit trail और account/device revocation।
- Security rules का Emulator Suite में positive और negative tests अनिवार्य।

## Android व्यवहार
- Location केवल runtime permission और in-app sharing consent के बाद लें।
- Background location की आवश्यकता/औचित्य अलग से समझाएँ; अनुमति न मिले तो feature बंद और स्थिति स्पष्ट दिखे।
- हर location के साथ capturedAt और accuracy दिखाएँ; stale या unavailable location को live न कहें।
- Android background restrictions, battery saver, network loss और force-stop के कारण delivery में देरी/विफलता संभव है। ऐप इसे साफ बताए और retry queue सीमित रखे।
- Accelerometer motion केवल संभावित घटना का संकेत है; अकेले motion से trusted contacts को emergency dispatch न करें। User confirmation या स्पष्ट रूप से चुना गया trigger policy आवश्यक है।
- User stop/revoke, logout, account deletion और permission revocation सभी sharing को बंद करें।

## डेटा मॉडल (प्रस्ताव)
- users/{uid}: displayName, createdAt, accountStatus
- pairingInvites/{inviteId}: creatorUid, codeHash, expiresAt, consumedAt, status
- pairings/{pairingId}: memberUids[], consentByUid, scopesByUid, createdAt, revokedAt
- pairings/{pairingId}/locations/{uid}: lat, lng, accuracyM, capturedAt, expiresAt
- pairings/{pairingId}/events/{eventId}: ownerUid, eventType, createdAt, locationRef, deliveryState, expiresAt

यह illustrative schema है; production rules और server-side functions के बिना इसे deploy न करें।

## Release blockers
- Firebase/अन्य backend project owner द्वारा बनाया और billing/security settings सत्यापित किया जाना।
- Android application ID, signing key और backend configuration सुरक्षित तरीके से जोड़ना; private keys/service-account JSON को chat या public GitHub में कभी न डालें।
- Firestore/Realtime Database rules, Cloud Functions और emulator tests लिखना।
- दो वास्तविक Android फोन पर mutual consent, revoke, offline, stale GPS, permission denial और unauthorized access tests पास करना।
- Privacy Policy में location purpose, retention, recipients, deletion और support contact स्पष्ट करना।

## सीमाएँ
यह network 24/7 सुरक्षा, खतरे की पहचान, संदेश पहुँचने या emergency response की गारंटी नहीं देता। मोबाइल बंद, force-stopped, offline, permission denied या OS restrictions होने पर updates रुक सकते हैं। 112 call उपयोगकर्ता स्वयं करेगा।
