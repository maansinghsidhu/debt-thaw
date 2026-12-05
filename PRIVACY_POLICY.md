# DebtThaw — Privacy Policy

**Last Updated:** 2026-12-03 · **Package IDs:** `com.debtthaw` (Google Play) · `io.appfactory.debtthaw` (FOSS)

> **Languages:** English | [Español](docs/i18n/PRIVACY_POLICY.es.md) | [Português (Brasil)](docs/i18n/PRIVACY_POLICY.pt-BR.md) | [Français](docs/i18n/PRIVACY_POLICY.fr.md) | [Deutsch](docs/i18n/PRIVACY_POLICY.de.md) | [Italiano](docs/i18n/PRIVACY_POLICY.it.md) | [日本語](docs/i18n/PRIVACY_POLICY.ja.md) | [한국어](docs/i18n/PRIVACY_POLICY.ko.md) | [简体中文](docs/i18n/PRIVACY_POLICY.zh-CN.md) | [हिन्दी](docs/i18n/PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](docs/i18n/PRIVACY_POLICY.id.md) | [Türkçe](docs/i18n/PRIVACY_POLICY.tr.md) | [العربية](docs/i18n/PRIVACY_POLICY.ar.md)

## 1. Offline-First & Zero Bank Logins
DebtThaw never requests bank credentials, account numbers, or third-party financial aggregator logins. All debt accounts, payment logs, windfalls, and amortization schedules are computed and stored **100% locally** on your device in an SQLite (Room) database.

## 2. Zero Ads & Zero Trackers
DebtThaw contains **no advertising SDKs**, **no behavioral analytics**, and **no third-party tracking libraries**.

## 3. Open-Source Offline Mode (`foss` Flavor)
The open-source `foss` build (distributed on F-Droid, IzzyOnDroid, and GitHub Releases) declares **zero `INTERNET` permission**. Your debt ledger, simulation settings, and AES-256-GCM encrypted vault backups stay strictly on your device.

## 4. Optional Cloud Sync (`play` Flavor)
Account sign-in is strictly optional. If you choose to sign in with Google or Email in the Google Play build, your account is isolated to DebtThaw's dedicated authentication tenant (`debt-thaw-68ldq`) and your ledger backups (encrypted in transit and at rest) are stored only under your user ID in DebtThaw's isolated Firestore database (`debt-thaw`). You can log out with one tap or permanently delete your cloud account and synced data anytime from **Settings** or via the [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#debt-thaw).

For full legal disclosures, see the [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#debt-thaw).

## 5. Local Storage Control & Data Portability
You retain full ownership of your data at all times:
- Export and restore **AES-256-GCM encrypted vault backups** (`.dtvault`) or printable PDF/CSV schedules directly from the app.
- Clear temporary exported cache files with one tap.
- Erase all local debt records or permanently delete your optional cloud account inside **Settings**.

## 6. Educational & Planning Disclaimer
DebtThaw provides mathematical debt snowball, avalanche, and refinance breakeven calculations for personal planning only — **not** financial, tax, or legal advice. Always verify payoff balances, APRs, and prepayment terms directly with your lenders.
