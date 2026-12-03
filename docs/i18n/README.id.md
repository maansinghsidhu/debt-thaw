# DebtThaw

> **Perencana pelunasan utang snowball, avalanche & pembayaran ekstra KPR offline tanpa login bank.**

> **Bahasa:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | **Bahasa Indonesia** | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](../../LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2026%2B)-green.svg)]()
[![FOSS](https://img.shields.io/badge/FOSS-100%25%20Open%20Source-orange.svg)](https://github.com/maansinghsidhu/debt-thaw)

DebtThaw adalah aplikasi keuangan pribadi Android yang mengutamakan privasi dan berjalan offline, dirancang untuk membantu Anda menaklukkan utang dengan strategi snowball dan avalanche yang terbukti efektif.

---

## Rincian Fitur Gratis vs. Pro

| Fitur | Paket Gratis | DebtThaw Pro |
| :--- | :---: | :---: |
| **Utang & Akun Offline** | Tak Terbatas (Tanpa Login Bank) | Tak Terbatas |
| **Snowball vs. Avalanche** | Perbandingan berdampingan | Urutan Kustom & Dwi-Mingguan |
| **Grafik & Amortisasi** | Grafik Horizon Kurva Ganda | Ekspor Penuh PDF & CSV |
| **Widget & Pintasan** | Widget Layar Utama Glance | Pintasan Aplikasi |
| **Simulator Bayar Ekstra** | Anggaran dasar | Penggeser Interaktif & Dana Sekaligus |
| **Cadangan & Keamanan** | Penyimpanan lokal | Cadangan Kata Sandi AES-256-GCM |
| **Ahli Strategi AI** | Mesin offline berbasis aturan | Integrasi Gemini AI (`src/play/`) |

*Catatan: DebtThaw menyertakan pengalih Pratinjau Gratis ↔ Pro bawaan di Setelan agar Anda dapat menguji semua fitur Pro secara lokal.*

---

## Jaminan Privasi

| Jaminan | Status | Detail |
| :--- | :---: | :--- |
| **Tanpa Login Bank** | ✅ | Tidak ada penyimpanan kredensial, hanya input manual. |
| **Tanpa Iklan** | ✅ | Antarmuka bersih tanpa gangguan komersial. |
| **Tanpa Pelacak** | ✅ | Penyimpanan data 100% offline di Room DB. |
| **Build FOSS Reproducible** | ✅ | Varian FOSS dibangun tanpa SDK berpemilik. |

---

## Ikhtisar Arsitektur

- **Stack**: Kotlin, Jetpack Compose, Material 3, Coroutines, Flow, Room, Glance Widgets.
- **Varian Ganda**:
  - `foss`: 100% open source, tanpa analitik, tanpa Firebase.
  - `play`: Penagihan Google Play opsional, Firebase Auth + Cloud Sync terisolasi opsional, dan Firebase AI Logic (`src/play/`).
- **Mesin**: Mesin Amortisasi Multi-Utang `BigDecimal` Kotlin murni.

---

## Bangun dari Kode Sumber

```bash
git clone https://github.com/maansinghsidhu/debt-thaw.git
cd debt-thaw
./gradlew assembleFossDebug
./gradlew assembleFossRelease
```

---

## Lisensi

Berlisensi di bawah Apache License, Version 2.0. Lihat [LICENSE](../../LICENSE) untuk detailnya.
