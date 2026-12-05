# DebtThaw — Gizlilik Politikası

**Son Güncelleme:** 2026-12-03 · **Paket Kimliği:** `io.appfactory.debtthaw`

> **Diller:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | **Türkçe** | [العربية](PRIVACY_POLICY.ar.md)

## 1. Önce Çevrimdışı ve Sıfır Banka Girişi
DebtThaw asla banka kimlik bilgileri, hesap numaraları veya üçüncü taraf finansal aracı girişleri istemez. Tüm borç hesapları, ödeme kayıtları, toplu ara ödemeler ve ödeme tabloları cihazınızda SQLite (Room) veritabanında **%100 yerel** olarak hesaplanır ve saklanır.

## 2. Sıfır Reklam ve Sıfır İzleyici
DebtThaw **hiçbir reklam SDK'sı**, **davranış analitiği** veya **üçüncü taraf izleme kütüphanesi** içermez.

## 3. Açık Kaynak Çevrimdışı Mod (`foss` Sürümü)
Açık kaynaklı `foss` derlemesi (F-Droid, IzzyOnDroid ve GitHub Releases üzerinden dağıtılır) **sıfır `INTERNET` izni** beyan eder. Borç defteriniz, simülasyon ayarlarınız ve AES-256-GCM şifreli kasa yedekleriniz yalnızca cihazınızda kalır.

## 4. İsteğe Bağlı Bulut Eşitleme (`play` Sürümü)
Hesap girişi tamamen isteğe bağlıdır. Google Play sürümünde Google veya E-posta ile giriş yapmayı seçerseniz hesabınız DebtThaw'a özel kimlik doğrulama kiracısına (`debt-thaw-68ldq`) izole edilir ve yedekler (aktarım sırasında ve beklerken şifreli) yalnızca kullanıcı kimliğiniz altında yalıtılmış Firestore veritabanında (`debt-thaw`) saklanır. İstediğiniz zaman **Ayarlar** üzerinden çıkış yapabilir veya bulut hesabınızı ve eşitlenen verileri [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#debt-thaw) üzerinden kalıcı olarak silebilirsiniz.

Ayrıntılar için [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#debt-thaw) sayfasına bakın.

## 5. Yerel Depolama Kontrolü ve Veri Taşınabilirliği
Verileriniz üzerindeki tam kontrol her zaman sizdedir:
- Doğrudan uygulamadan **AES-256-GCM şifreli kasa yedeklerini** (`.dtvault`) veya yazdırılabilir PDF/CSV tablolarını dışa aktarın ve geri yükleyin.
- Geçici dışa aktarma önbellek dosyalarını tek dokunuşla temizleyin.
- **Ayarlar** içinden tüm yerel borç kayıtlarını silin veya isteğe bağlı bulut hesabınızı kalıcı olarak kaldırın.

## 6. Eğitim ve Planlama Sorumluluk Reddi
DebtThaw yalnızca kişisel planlama amacıyla matematiksel kartopu, çığ ve yapılandırma başabaş hesaplamaları sunar — finansal, vergi veya hukuki tavsiye **değildir**. Kesin borç tutarlarını, faiz oranlarını ve erken ödeme koşullarını daima doğrudan alacaklılarınızla doğrulayın.
