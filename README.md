# DebtThaw

![DebtThaw Feature Graphic](fastlane/metadata/android/en-US/images/featureGraphic.png)

<!-- SCREENSHOTS:START -->
## Screenshots

| Screen 1 | Screen 2 | Screen 3 | Screen 4 |
| :---: | :---: | :---: | :---: |
| <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="210" alt="debt-thaw screenshot 1" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="210" alt="debt-thaw screenshot 2" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="210" alt="debt-thaw screenshot 3" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="210" alt="debt-thaw screenshot 4" /> |
<!-- SCREENSHOTS:END -->

> **Zero-bank-login offline debt snowball, avalanche & mortgage extra-payment payoff planner.**

> **Languages:** English | [Español](docs/i18n/README.es.md) | [Português (Brasil)](docs/i18n/README.pt-BR.md) | [Français](docs/i18n/README.fr.md) | [Deutsch](docs/i18n/README.de.md) | [Italiano](docs/i18n/README.it.md) | [日本語](docs/i18n/README.ja.md) | [한국어](docs/i18n/README.ko.md) | [简体中文](docs/i18n/README.zh-CN.md) | [हिन्दी](docs/i18n/README.hi.md) | [Bahasa Indonesia](docs/i18n/README.id.md) | [Türkçe](docs/i18n/README.tr.md) | [العربية](docs/i18n/README.ar.md)

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2026%2B)-green.svg)]()
[![FOSS](https://img.shields.io/badge/FOSS-100%25%20Open%20Source-orange.svg)](https://github.com/maansinghsidhu/debt-thaw)
[![Releases](https://img.shields.io/github/v/release/maansinghsidhu/debt-thaw?label=GitHub%20Releases)](https://github.com/maansinghsidhu/debt-thaw/releases)

**[App Landing Page](https://maansinghsidhu.github.io/northfield-software-ltd/apps/debt-thaw.html)** • **[Download APK (GitHub Releases)](https://github.com/maansinghsidhu/debt-thaw/releases)**

DebtThaw is a privacy-first, offline-first Android personal finance application engineered to help you conquer debt using proven snowball and avalanche payoff strategies.

---

## 🌟 Free vs. Pro Feature Breakdown

| Feature | Free Tier | DebtThaw Pro |
| :--- | :---: | :---: |
| **Offline Debts & Accounts** | Unlimited (Zero Bank Login) | Unlimited |
| **Snowball vs. Avalanche** | Side-by-side comparison | Advanced Custom Sort & Bi-Weekly |
| **Payoff Charts & Amortization** | Dual-Curve Horizon Chart | Full PDF & CSV Export |
| **Widgets & Shortcuts** | Glance Home Screen Widget | App Shortcuts & Quick Tiles |
| **Extra-Payment Simulator** | Basic budgeting | Interactive Slider & Windfalls |
| **Backup & Security** | Local storage | AES-256-GCM Password Backup |
| **AI Strategist** | Rule-based offline engine | Gemini AI Integration (`src/play/`) |

*Note: DebtThaw includes a built-in Free ↔ Pro Preview Switcher in Settings so you can test all Pro features locally before unlocking.*

---

## 🛡️ Privacy Guarantee

| Guarantee | Status | Details |
| :--- | :---: | :--- |
| **Zero Bank Login** | ✅ | No credential storage, manual entry only. |
| **Zero Ads** | ✅ | Clean UI with zero commercial distractions. |
| **Zero Trackers** | ✅ | 100% offline data retention in Room DB. |
| **Reproducible FOSS Build** | ✅ | FOSS flavor builds without proprietary SDKs. |

---

## 🛠️ Architecture Overview

- **Stack**: Kotlin, Jetpack Compose, Material 3, Coroutines, Flow, Room, Glance Widgets.
- **Dual Flavors**: 
  - `foss`: 100% open source, zero analytics, zero Firebase.
  - `play`: Optional Google Play billing, optional Firebase Auth + isolated Cloud Sync, and Firebase AI Logic (`src/play/`).
- **Engine**: Pure-Kotlin BigDecimal Multi-Debt Amortization Engine.

---

## 🚀 Build from Source

```bash
# Clone repository
git clone https://github.com/maansinghsidhu/debt-thaw.git
cd debt-thaw

# Build FOSS debug APK
./gradlew assembleFossDebug

# Build FOSS release APK
./gradlew assembleFossRelease
```

---

## 📄 License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) for details.
