# DebtThaw — Kebijakan Privasi

**Pembaruan Terakhir:** 2026-12-03 · **ID Paket:** `io.appfactory.debtthaw`

> **Bahasa:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | **Bahasa Indonesia** | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Offline-First & Tanpa Login Bank
DebtThaw tidak pernah meminta kredensial bank, nomor rekening, atau login agregator keuangan pihak ketiga. Semua akun utang, catatan pembayaran, dana tambahan, dan jadwal amortisasi dihitung serta disimpan **100% secara lokal** di perangkat Anda dalam database SQLite (Room).

## 2. Bebas Iklan & Bebas Pelacak
DebtThaw **tidak mengandung SDK iklan**, **tidak ada analitik perilaku**, dan **tidak ada pustaka pelacakan pihak ketiga**.

## 3. Mode Offline Open-Source (Varian `foss`)
Build open-source `foss` (didistribusikan di F-Droid, IzzyOnDroid, dan GitHub Releases) menyatakan **nol izin `INTERNET`**. Catatan utang, pengaturan simulasi, dan cadangan brankas terenkripsi AES-256-GCM Anda tetap berada secara eksklusif di perangkat Anda.

## 4. Sinkronisasi Cloud Opsional (Varian `play`)
Login akun bersifat sepenuhnya opsional. Jika Anda memilih masuk dengan Google atau Email pada build Google Play, akun Anda diisolasi ke tenant autentikasi khusus DebtThaw (`debt-thaw-68ldq`) dan cadangan catatan Anda (terenkripsi saat transit dan saat disimpan) hanya disimpan di bawah ID pengguna Anda pada database Firestore terisolasi (`debt-thaw`). Anda dapat keluar dengan satu ketukan atau menghapus permanen akun cloud dan data tersinkron kapan saja dari **Setelan** atau melalui [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#debt-thaw).

Lihat juga [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#debt-thaw).

## 5. Kontrol Penyimpanan Lokal & Portabilitas Data
Anda memegang kendali penuh atas data Anda setiap saat:
- Ekspor dan pulihkan **cadangan brankas terenkripsi AES-256-GCM** (`.dtvault`) atau jadwal PDF/CSV siap cetak langsung dari aplikasi.
- Bersihkan file cache ekspor sementara dengan satu ketukan.
- Hapus semua catatan utang lokal atau hapus permanen akun cloud opsional Anda di dalam **Setelan**.

## 6. Penafian Edukasi & Perencanaan
DebtThaw menyediakan perhitungan matematis snowball, avalanche, dan titik impas refinancing untuk perencanaan pribadi saja — **bukan** nasihat keuangan, pajak, atau hukum. Selalu verifikasi saldo pelunasan, bunga, dan ketentuan pelunasan dipercepat langsung kepada pemberi pinjaman Anda.
