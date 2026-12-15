# AHADS 6.33 — Android Auto Sensor Prototype

## शामिल सुविधाएँ
- हिंदी Android स्क्रीन
- न्यूनतम 5 मिनट Safety Check-in timer
- Safe / Need Help alert screen
- भारत के 112 dialer को खोलने का बटन (कॉल उपयोगकर्ता स्वयं करता है)
- Emergency contact के लिए SMS composer (Send उपयोगकर्ता स्वयं दबाता है)
- Accelerometer motion indicator और vibration/notification alert
- वैकल्पिक AHADS-SOS नाम वाले BLE beacon की scan सुविधा
- उपयोगकर्ता द्वारा AUTO SENSOR ACTIVATE करने के बाद अगली बार ऐप खोलने पर monitoring फिर शुरू करने का प्रयास

## पहली बार चालू करना
1. APK install करके AHADS 6.33 खोलें।
2. Android के Notifications और Bluetooth permissions को अनुमति दें।
3. Emergency contact और Check-in समय सेट करें (कम से कम 5 मिनट)।
4. **AUTO SENSOR ACTIVATE** दबाएँ। ऊपर Android का ongoing notification दिखना चाहिए।
5. फोन की हलचल और alert का परीक्षण केवल सुरक्षित वातावरण में करें।
6. ऐप को बंद/force-stop करने, फोन reboot होने, battery saver या निर्माता की background restrictions के बाद monitoring जारी रहने की गारंटी नहीं है। ऐप खोलने पर पहले से चुनी monitoring फिर शुरू करने का प्रयास किया जाएगा।

## महत्वपूर्ण सीमाएँ
- Accelerometer की हलचल खतरे का प्रमाण नहीं है; सामान्य गतिविधि से भी संकेत बन सकता है।
- BLE scan केवल compatible AHADS-SOS beacon के विज्ञापन संकेत पर निर्भर है; यह आसपास के सभी लोगों/खतरों को नहीं पहचानता।
- इस Android alpha में GPS location sharing, cloud monitoring, smartwatch integration, automatic SMS/call dispatch या किसी व्यक्ति के अगले कदम का अनुमान शामिल नहीं है।
- 112 बटन केवल dialer खोलता है; SMS composer केवल संदेश तैयार करता है। उपयोगकर्ता को कार्रवाई स्वयं करनी है।
- यह प्रमाणित emergency/life-saving device नहीं है। सार्वजनिक लॉन्च से पहले वास्तविक उपकरणों पर QA, privacy/security review और कानूनी/Play policy समीक्षा आवश्यक है।

## Build
Repository root में इस folder की सभी files upload करें (ZIP को अकेली file की तरह नहीं)। GitHub Actions → **AHADS 6.33 Android build** → Run workflow. सफल build के बाद Artifacts से `AHADS-6.33-debug-apk` लें। यह debug APK है, signed production APK/AAB नहीं।
