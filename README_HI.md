# AHADS 6.33 — Android Auto Sensor Prototype

## अभी उपलब्ध सुविधाएँ
- हिंदी Android स्क्रीन।
- न्यूनतम 5 मिनट Safety Check-in timer।
- Safe / Need Help alert screen।
- भारत के 112 dialer को खोलने का बटन (कॉल उपयोगकर्ता स्वयं करता है)।
- Emergency contact के लिए SMS composer (Send उपयोगकर्ता स्वयं दबाता है)।
- Accelerometer motion indicator तथा vibration/notification alert।
- उपयोगकर्ता द्वारा AUTO SENSOR ACTIVATE करने के बाद monitoring चालू करने का प्रयास।
- उपयोगकर्ता की अनुमति से reboot/app update के बाद monitoring बहाल करने का प्रयास और बची हुई Check-in deadline सुरक्षित रखना।

## पहली बार चालू करना
1. APK install करके AHADS 6.33 खोलें।
2. Notifications और Location की अनुमति केवल जरूरत और अपनी सहमति से दें।
3. Emergency contact और Check-in समय सेट करें (कम से कम 5 मिनट)।
4. **AUTO SENSOR ACTIVATE** दबाएँ। Android का ongoing notification दिखना चाहिए।
5. फोन की हलचल और alert का परीक्षण केवल सुरक्षित वातावरण में करें।
6. ऐप को force-stop करने, battery saver, Android/OEM background restrictions या permission हटने के बाद monitoring जारी रहने की गारंटी नहीं है।

## जरूरी सीमाएँ
- Accelerometer केवल फोन की हलचल का संकेत दर्ज करता है; यह गिरने, हमले या खतरे का विश्वसनीय प्रमाण नहीं है।
- अनधिकृत Bluetooth beacon से झूठे SOS अलर्ट रोकने के लिए फिलहाल BLE beacon scan और उससे जुड़ी permissions हटा दी गई हैं।
- दो AHADS फोन के बीच सुरक्षित pairing, consent-based location/activity sharing और cloud/relay network अभी उपलब्ध नहीं है।
- इस prototype में GPS से नई live location प्राप्त करके contacts को भेजने की सुविधा अभी तैयार/परीक्षित नहीं है। SMS में यदि last-known location मिले तो उसे LIVE नहीं बताया जाता।
- 112 बटन केवल dialer खोलता है; SMS composer केवल संदेश तैयार करता है। उपयोगकर्ता को कार्रवाई स्वयं करनी है।
- यह certified emergency/life-saving device नहीं है और खतरे की पहचान या सुरक्षा की गारंटी नहीं देता।

## Build
GitHub Actions workflow से अभी debug APK बनता है। Debug APK signed customer release नहीं है। सार्वजनिक लॉन्च से पहले release signing, वास्तविक Android फोन पर QA, privacy/security review, policy/legal review और customer support व्यवस्था आवश्यक है।
