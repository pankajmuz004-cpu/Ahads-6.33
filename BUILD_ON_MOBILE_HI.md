# AHADS 6.33 — मोबाइल से Cloud Build (हिंदी)

यह प्रक्रिया कंप्यूटर के बिना GitHub की cloud build सुविधा से **debug APK** बना सकती है। GitHub account और इंटरनेट जरूरी हैं। यह signed Play Store release नहीं है।

## मोबाइल से build करने के चरण
1. Chrome में GitHub खोलें और sign in करें।
2. New repository बनाएं: `ahads-633-android`। इसे Public या Private रख सकते हैं।
3. इस ZIP को फोन में extract करें। अंदर `settings.gradle`, `build.gradle`, `app/` और `.github/` वाला पूरा project repository में upload करें। ZIP को repository में अकेली file की तरह upload न करें; उसकी सभी files/folders repository root में जाएँ।
4. GitHub repository में **Actions** tab खोलें। यदि पहली बार workflow है, तो workflow enable करें।
5. `AHADS 6.33 Android build` workflow चुनें और **Run workflow** दबाएँ।
6. Build पूरा होने पर workflow run खोलें। नीचे **Artifacts** में `AHADS-6.33-debug-apk` डाउनलोड करें।
7. ZIP extract करके `app-debug.apk` अपने Android फोन में install करें। Android पूछे तो केवल इसी अपने बनाए test APK के लिए install permission दें।

## ध्यान दें
- यह workflow केवल debug APK बनाता है; signed AAB, Play Store listing या production release नहीं।
- Build pass होना केवल compilation check है; इससे GPS, sensor accuracy, background operation या emergency reliability प्रमाणित नहीं होती।
- इस alpha में GPS module शामिल नहीं है। BLE alert के लिए compatible AHADS-SOS beacon जरूरी है।
- इस APK को अभी सार्वजनिक सुरक्षा/जीवनरक्षक उपकरण बताकर न बेचें। पहले वास्तविक फोन पर परीक्षण, privacy/security review और Play policy review करें।
- GitHub login या file upload में समस्या हो तो स्क्रीनशॉट भेजें; एक समय में एक चरण करेंगे।
