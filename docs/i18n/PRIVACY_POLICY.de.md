# DebtThaw — Datenschutzerklärung

**Stand:** 2026-12-03 · **Paket-ID:** `io.appfactory.debtthaw`

> **Sprachen:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | **Deutsch** | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Offline-First & keine Bank-Logins
DebtThaw fragt niemals nach Bankzugangsdaten, Kontonummern oder Finanz-Aggregatoren von Drittanbietern. Alle Schulden, Zahlungsprotokolle, Sonderzahlungen und Tilgungspläne werden **100 % lokal** auf Ihrem Gerät in einer SQLite-Datenbank (Room) berechnet und gespeichert.

## 2. Keine Werbung & keine Tracker
DebtThaw enthält **keine Werbe-SDKs**, **keine Verhaltensanalyse** und **keine Tracking-Bibliotheken von Drittanbietern**.

## 3. Open-Source-Offline-Modus (`foss`-Variante)
Der Open-Source-Build `foss` (F-Droid, IzzyOnDroid und GitHub Releases) deklariert **keinerlei `INTERNET`-Berechtigung**. Ihr Schuldenbuch, Simulationen und AES-256-GCM-verschlüsselte Backups verbleiben ausschließlich auf Ihrem Gerät.

## 4. Optionale Cloud-Synchronisierung (`play`-Variante)
Eine Anmeldung ist strikt optional. Wenn Sie sich in der Google-Play-Version mit Google oder E-Mail anmelden, ist Ihr Konto im dedizierten Auth-Tenant (`debt-thaw-68ldq`) isoliert und Backups (bei Übertragung und Speicherung verschlüsselt) liegen nur unter Ihrer Benutzer-ID in der isolierten Firestore-Datenbank (`debt-thaw`). Sie können sich jederzeit abmelden oder Ihr Cloud-Konto unter **Einstellungen** oder über das [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#debt-thaw) dauerhaft löschen.

Weitere rechtliche Hinweise finden Sie in der [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#debt-thaw).

## 5. Lokale Kontrolle & Datenportabilität
Sie behalten jederzeit die volle Kontrolle über Ihre Daten:
- Exportieren und importieren Sie **AES-256-GCM-verschlüsselte Tresor-Backups** (`.dtvault`) oder druckbare PDF-/CSV-Pläne direkt in der App.
- Leeren Sie temporäre Export-Caches mit einem Tipp.
- Löschen Sie alle lokalen Daten oder Ihr Cloud-Konto jederzeit in den **Einstellungen**.

## 6. Bildungs- & Planungshinweis
DebtThaw bietet mathematische Schneeball-, Lawinen- und Umschuldungsberechnungen ausschließlich zur persönlichen Planung — **keine** Finanz-, Steuer- oder Rechtsberatung. Prüfen Sie Salden und Konditionen immer direkt bei Ihren Kreditgebern.
