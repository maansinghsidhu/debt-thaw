# DebtThaw (डेटथॉ)

> **बिना बैंक लॉगिन के ऑफ़लाइन ऋण स्नोबॉल, एवलॉन्च और होम लोन अतिरिक्त-भुगतान योजनाकार।**

> **भाषाएं:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | **हिन्दी** | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](../../LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2026%2B)-green.svg)]()
[![FOSS](https://img.shields.io/badge/FOSS-100%25%20Open%20Source-orange.svg)](https://github.com/maansinghsidhu/debt-thaw)

DebtThaw एक गोपनीयता-प्रथम, ऑफ़लाइन-प्रथम Android व्यक्तिगत वित्त ऐप है, जिसे सिद्ध स्नोबॉल और एवलॉन्च भुगतान रणनीतियों का उपयोग करके आपको ऋण मुक्त होने में मदद करने के लिए तैयार किया गया है।

---

## मुफ़्त बनाम Pro सुविधाएं

| सुविधा | मुफ़्त टियर | DebtThaw Pro |
| :--- | :---: | :---: |
| **ऑफ़लाइन ऋण और खाते** | असीमित (कोई बैंक लॉगिन नहीं) | असीमित |
| **स्नोबॉल बनाम एवलॉन्च** | साथ-साथ तुलना | कस्टम क्रम और पाक्षिक त्वरक |
| **चार्ट और परिशोधन** | डुअल-कर्व क्षितिज चार्ट | पूर्ण PDF और CSV निर्यात |
| **विजेट और शॉर्टकट** | Glance होम स्क्रीन विजेट | ऐप शॉर्टकट |
| **अतिरिक्त-भुगतान सिम्युलेटर** | बुनियादी बजट | इंटरैक्टिव स्लाइडर और एकमुश्त राशि |
| **बैकअप और सुरक्षा** | स्थानीय संग्रहण | AES-256-GCM पासवर्ड बैकअप |
| **AI रणनीतिकार** | नियम-आधारित ऑफ़लाइन इंजन | Gemini AI एकीकरण (`src/play/`) |

*नोट: DebtThaw की सेटिंग्स में एक अंतर्निहित मुफ़्त ↔ Pro पूर्वावलोकन स्विच शामिल है ताकि आप अनलॉक करने से पहले स्थानीय रूप से सभी Pro सुविधाओं का परीक्षण कर सकें।*

---

## गोपनीयता गारंटी

| गारंटी | स्थिति | विवरण |
| :--- | :---: | :--- |
| **कोई बैंक लॉगिन नहीं** | ✅ | कोई क्रेडेंशियल संग्रहण नहीं, केवल मैन्युअल प्रविष्टि। |
| **शून्य विज्ञापन** | ✅ | बिना किसी व्यावसायिक व्यवधान के स्वच्छ UI। |
| **शून्य ट्रैकर** | ✅ | Room DB में 100% ऑफ़लाइन डेटा। |
| **पुनरुत्पादनीय FOSS बिल्ड** | ✅ | FOSS फ़्लेवर बिना मालिकाना SDK के बनता है। |

---

## आर्किटेक्चर अवलोकन

- **स्टैक**: Kotlin, Jetpack Compose, Material 3, Coroutines, Flow, Room, Glance Widgets।
- **दो फ़्लेवर**:
  - `foss`: 100% ओपन सोर्स, शून्य विश्लेषण, शून्य Firebase।
  - `play`: वैकल्पिक Google Play बिलिंग, वैकल्पिक Firebase Auth + पृथक क्लाउड सिंक और Firebase AI Logic (`src/play/`)।
- **इंजन**: शुद्ध Kotlin `BigDecimal` मल्टी-ऋण परिशोधन इंजन।

---

## सोर्स से बिल्ड करें

```bash
git clone https://github.com/maansinghsidhu/debt-thaw.git
cd debt-thaw
./gradlew assembleFossDebug
./gradlew assembleFossRelease
```

---

## लाइसेंस

Apache License, Version 2.0 के अंतर्गत लाइसेंस प्राप्त। विवरण के लिए [LICENSE](../../LICENSE) देखें।
