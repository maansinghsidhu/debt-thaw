# DebtThaw

> **Banka girişi gerektirmeyen çevrimdışı kartopu, çığ ve konut kredisi ek ödeme planlayıcı.**

> **Diller:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | **Türkçe** | [العربية](README.ar.md)

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](../../LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2026%2B)-green.svg)]()
[![FOSS](https://img.shields.io/badge/FOSS-100%25%20Open%20Source-orange.svg)](https://github.com/maansinghsidhu/debt-thaw)

DebtThaw, kanıtlanmış kartopu ve çığ ödeme stratejilerini kullanarak borçlarınızı yenmenize yardımcı olmak için tasarlanmış gizlilik ve çevrimdışı öncelikli bir Android kişisel finans uygulamasıdır.

---

## Ücretsiz vs. Pro Özellik Dağılımı

| Özellik | Ücretsiz Plan | DebtThaw Pro |
| :--- | :---: | :---: |
| **Çevrimdışı Borçlar ve Hesaplar** | Sınırsız (Banka Girişi Yok) | Sınırsız |
| **Kartopu vs. Çığ** | Yan yana karşılaştırma | Özel Sıralama ve İki Haftalık |
| **Ödeme Grafikleri ve Tablolar** | Çift Eğrili Ufuk Grafiği | Tam PDF ve CSV Dışa Aktarma |
| **Widget ve Kısayollar** | Glance Ana Ekran Widget'ı | Uygulama Kısayolları |
| **Ek Ödeme Simülatörü** | Temel bütçeleme | Etkileşimli Kaydırıcı ve Ara Ödemeler |
| **Yedekleme ve Güvenlik** | Yerel depolama | AES-256-GCM Parolalı Yedekleme |
| **AI Stratejist** | Kural tabanlı çevrimdışı motor | Gemini AI Entegrasyonu (`src/play/`) |

*Not: DebtThaw, kilidi açmadan önce tüm Pro özelliklerini yerel olarak test edebilmeniz için Ayarlar'da yerleşik bir Ücretsiz ↔ Pro Önizleme Anahtarı içerir.*

---

## Gizlilik Garantisi

| Garanti | Durum | Detaylar |
| :--- | :---: | :--- |
| **Sıfır Banka Girişi** | ✅ | Kimlik bilgisi saklanmaz, yalnızca manuel giriş. |
| **Sıfır Reklam** | ✅ | Ticari dikkat dağıtıcılar olmadan temiz arayüz. |
| **Sıfır İzleyici** | ✅ | Room DB'de %100 çevrimdışı veri saklama. |
| **Tekrarlanabilir FOSS Derlemesi** | ✅ | FOSS sürümü özel SDK'lar olmadan derlenir. |

---

## Mimari Genel Bakış

- **Yığın**: Kotlin, Jetpack Compose, Material 3, Coroutines, Flow, Room, Glance Widgets.
- **Çift Sürüm**:
  - `foss`: %100 açık kaynak, sıfır analitik, sıfır Firebase.
  - `play`: İsteğe bağlı Google Play faturalandırması, isteğe bağlı Firebase Auth + yalıtılmış Bulut Eşitleme ve Firebase AI Logic (`src/play/`).
- **Motor**: Saf Kotlin `BigDecimal` Çoklu Borç Ödeme Motoru.

---

## Kaynaktan Derleme

```bash
git clone https://github.com/maansinghsidhu/debt-thaw.git
cd debt-thaw
./gradlew assembleFossDebug
./gradlew assembleFossRelease
```

---

## Lisans

Apache License, Version 2.0 altında lisanslanmıştır. Ayrıntılar için [LICENSE](../../LICENSE) dosyasına bakın.
