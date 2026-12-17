# AHADS 6.33 — Free + Premium Business Model (Hindi)

**दस्तावेज़ स्थिति:** प्रस्तावित योजना — भुगतान सुविधा अभी ऐप में लागू नहीं है।  
**उत्पाद स्थिति:** वर्तमान Android build एक परीक्षण/प्रोटोटाइप build है; सार्वजनिक सुरक्षा-उत्पाद के रूप में प्रमाणित नहीं।

## 1. मूल सिद्धांत

AHADS 6.33 का उद्देश्य व्यक्तिगत सुरक्षा check-in और आपातकालीन सहायता तक पहुँच को सरल बनाना है। इसलिए बुनियादी सुरक्षा सुविधाएँ हमेशा मुफ्त रहेंगी। किसी आपात स्थिति में SOS/112 जैसी आवश्यक सुविधा को भुगतान के पीछे लॉक नहीं किया जाएगा।

## 2. Free — हमेशा मुफ्त

- Safety Check-in timer (न्यूनतम 5 मिनट सहित, जहाँ समर्थित हो)
- Safe / Need Help जैसे मूल check-in controls
- ऐप से 112 dialer खोलना; कॉल उपयोगकर्ता स्वयं पुष्टि करेगा
- Emergency message/SMS composer खोलना; संदेश उपयोगकर्ता स्वयं जाँचकर भेजेगा
- एक प्राथमिक emergency contact सहेजना
- स्थानीय emergency event history देखना
- आवश्यक permission और privacy controls
- सुरक्षा सीमाओं और ऐप की वास्तविक क्षमताओं की स्पष्ट जानकारी

**महत्वपूर्ण:** उपलब्धता Android version, फोन के hardware, permissions और battery restrictions पर निर्भर हो सकती है। Motion sensor संकेत खतरे का प्रमाण या भरोसेमंद fall/threat detection नहीं हैं।

## 3. Premium — प्रस्तावित, अभी उपलब्ध नहीं

भुगतान तभी शुरू हो जब सुविधाएँ बनें, परीक्षण हों और उपयोगकर्ता को स्पष्ट रूप से बताई जाएँ।

संभावित Premium सुविधाएँ:
- अधिक emergency contacts और contact groups
- वैकल्पिक family check-in sharing, केवल स्पष्ट सहमति से
- अतिरिक्त reminder और check-in schedules
- स्थानीय history का encrypted backup/export विकल्प
- उपयोगकर्ता-नियंत्रित अतिरिक्त customization
- प्राथमिकता वाला customer support

Premium में भी 112 dialer, मूल check-in और आवश्यक emergency सहायता मुफ्त रहेगी। कोई भी location sharing डिफ़ॉल्ट रूप से बंद, permission-based और स्पष्ट opt-in होगी।

## 4. शुरुआती मूल्य परीक्षण (भारत)

ये केवल बाजार-परीक्षण के लिए सुझाए गए मूल्य हैं; अभी ऐप में लागू या अंतिम नहीं हैं।

| योजना | प्रस्तावित मूल्य |
|---|---:|
| Free | ₹0 |
| Premium Monthly | ₹49 / माह |
| Premium Annual | ₹399 / वर्ष |

पहले सीमित pilot में वास्तविक उपयोगकर्ता प्रतिक्रिया लें। उसके बाद ही कीमत तय करें। भुगतान, subscription cancellation, refund और GST/कानूनी आवश्यकताओं की व्यवस्था लागू किए बिना शुल्क न लें।

## 5. भरोसा, गोपनीयता और सुरक्षा

- उपयोगकर्ता की location, contacts या emergency history को विज्ञापन के लिए न बेचें।
- Location और SMS जैसी permissions केवल संबंधित सुविधा के समय माँगें।
- जहाँ संभव हो, डेटा फोन पर ही रखें; cloud sync केवल opt-in और सुरक्षित व्यवस्था के बाद।
- डेटा संग्रह, रखने की अवधि, हटाने और संपर्क करने की प्रक्रिया Privacy Policy में साफ लिखें।
- Emergency screen पर विज्ञापन न दिखाएँ।
- “गारंटीड सुरक्षा”, “खतरे की भविष्यवाणी”, “हर दुर्घटना का पता” या “स्वचालित पुलिस सहायता” जैसे दावे न करें।
- ऐप स्वयं 112 कॉल या SMS भेजता है ऐसा दावा न करें; वर्तमान व्यवहार में उपयोगकर्ता को dialer/SMS composer में पुष्टि करनी होती है।

## 6. सार्वजनिक लॉन्च से पहले अनिवार्य गेट

1. Signed release APK/AAB और सुरक्षित signing-key प्रक्रिया।
2. वास्तविक Android फोन पर foreground/background, screen-lock, reboot और battery-saver परीक्षण।
3. GPS कोड/permission/accuracy का वास्तविक परीक्षण; सफल होने से पहले GPS sharing का दावा नहीं।
4. Emergency contact, message, event history और data deletion का परीक्षण।
5. Privacy Policy, Terms, support contact और incident-response प्रक्रिया।
6. Google Play policy तथा लागू भारतीय कानूनों की समीक्षा।
7. Premium खरीद/restore/cancel/refund flow का परीक्षण — इससे पहले कोई भुगतान न लें।

## 7. चरणबद्ध व्यावसायिक योजना

- **चरण A — Closed testing:** सीमित आमंत्रित उपयोगकर्ता; कोई भुगतान नहीं।
- **चरण B — Free pilot:** उपयोगिता, battery impact, alert reliability और feedback मापें।
- **चरण C — Premium beta:** केवल पूरी तरह बनी अतिरिक्त सुविधाएँ; स्पष्ट consent और billing।
- **चरण D — Public launch:** सभी release gates पास होने और support व्यवस्था तैयार होने के बाद।

**वर्तमान निर्णय:** अभी AHADS 6.33 को परीक्षण प्रोटोटाइप के रूप में रखें। पहले विश्वसनीयता, गोपनीयता और release readiness पूरी करें; फिर Free + Premium मॉडल शुरू करें।
