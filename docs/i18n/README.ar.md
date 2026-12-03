# DebtThaw (ديت ثو)

> **مخطط سداد الديون دون إنترنت ودون تسجيل دخول بنكي — كرة الثلج، الانهيار الجليدي، وتسريع سداد الرهن العقاري.**

> **اللغات:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | **العربية**

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](../../LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2026%2B)-green.svg)]()
[![FOSS](https://img.shields.io/badge/FOSS-100%25%20Open%20Source-orange.svg)](https://github.com/maansinghsidhu/debt-thaw)

تطبيق DebtThaw هو تطبيق أندرويد للتمويل الشخصي يضع الخصوصية والعمل دون اتصال أولاً، ومصمم لمساعدتك على إنهاء الديون باستخدام استراتيجيات كرة الثلج والانهيار الجليدي المثبتة.

---

## مقارنة ميزات الخطة المجانية مقابل Pro

| الميزة | الخطة المجانية | DebtThaw Pro |
| :--- | :---: | :---: |
| **الديون والحسابات دون إنترنت** | غير محدودة (دون دخول بنكي) | غير محدودة |
| **كرة الثلج مقابل الانهيار** | مقارنة جنباً إلى جنب | ترتيب مخصص ومسرّع كل أسبوعين |
| **المخططات وجدول الاستهلاك** | مخطط الأفق المزدوج | تصدير كامل بصيغة PDF و CSV |
| **الأدوات والاختصارات** | أداة Glance للشاشة الرئيسية | اختصارات التطبيق |
| **محاكي الدفعة الإضافية** | ميزانية أساسية | شريط تمرير تفاعلي ودفعات مقطوعة |
| **النسخ الاحتياطي والأمان** | تخزين محلي | نسخ احتياطي مشفر AES-256-GCM بكلمة مرور |
| **مخطط الذكاء الاصطناعي** | محرك قواعد محلي دون اتصال | تكامل Gemini AI (`src/play/`) |

*ملاحظة: يتضمن DebtThaw مبدّل معاينة المجاني ↔ Pro في الإعدادات لتجربة جميع ميزات Pro محلياً قبل الترقية.*

---

## ضمان الخصوصية

| الضمان | الحالة | التفاصيل |
| :--- | :---: | :--- |
| **دون تسجيل دخول بنكي** | ✅ | لا تخزين لبيانات الاعتماد، إدخال يدوي فقط. |
| **صفر إعلانات** | ✅ | واجهة نظيفة بلا أي إعلانات أو تشتيت. |
| **صفر متتبعات** | ✅ | بقاء البيانات 100% دون اتصال في Room DB. |
| **بناء FOSS قابل للتحقق** | ✅ | نسخة FOSS تُبنى دون أي حزم برمجية محتكرة. |

---

## نظرة عامة على البنية

- **التقنيات**: Kotlin, Jetpack Compose, Material 3, Coroutines, Flow, Room, Glance Widgets.
- **نكهتان للبناء**:
  - `foss`: مفتوح المصدر 100%، بلا تحليلات، بلا Firebase.
  - `play`: فوترة Google Play اختيارية، ومصادقة Firebase + مزامنة سحابية معزولة اختيارية، وFirebase AI Logic (`src/play/`).
- **المحرك**: محرك استهلاك متعدد الديون مكتوب بلغة Kotlin الصافية باستخدام `BigDecimal`.

---

## البناء من المصدر

```bash
git clone https://github.com/maansinghsidhu/debt-thaw.git
cd debt-thaw
./gradlew assembleFossDebug
./gradlew assembleFossRelease
```

---

## الترخيص

مرخص بموجب رخصة Apache، الإصدار 2.0. راجع [LICENSE](../../LICENSE) للتفاصيل.
