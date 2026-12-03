# DebtThaw

> **Offline-Schuldenplaner für Schneeball-, Lawinen- und Sondertilgungsstrategien – ganz ohne Bank-Login.**

> **Sprachen:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | **Deutsch** | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![Lizenz](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](../../LICENSE)
[![Plattform](https://img.shields.io/badge/Platform-Android%20(API%2026%2B)-green.svg)]()
[![FOSS](https://img.shields.io/badge/FOSS-100%25%20Open%20Source-orange.svg)](https://github.com/maansinghsidhu/debt-thaw)

DebtThaw ist eine datenschutzfreundliche Offline-Android-App für persönliche Finanzen, mit der Sie Schulden mithilfe bewährter Schneeball- und Lawinenstrategien abbauen.

---

## Gratis vs. Pro Funktionsübersicht

| Funktion | Gratis-Stufe | DebtThaw Pro |
| :--- | :---: | :---: |
| **Offline-Schulden & Konten** | Unbegrenzt (kein Bank-Login) | Unbegrenzt |
| **Schneeball vs. Lawine** | Direkter Vergleich | Eigene Sortierung & 14-Tage-Turbo |
| **Diagramme & Tilgungsplan** | Doppelkurven-Tilgungsdiagramm | Vollständiger PDF- & CSV-Export |
| **Widgets & Verknüpfungen** | Glance-Startbildschirm-Widget | App-Shortcuts |
| **Sondertilgungs-Simulator** | Basisbudget | Interaktiver Regler & Sonderzahlungen |
| **Backup & Sicherheit** | Lokaler Speicher | AES-256-GCM Passwort-Backup |
| **KI-Stratege** | Regelbasierte Offline-Engine | Gemini AI Integration (`src/play/`) |

*Hinweis: DebtThaw enthält einen Gratis ↔ Pro Umschalter in den Einstellungen für lokale QA-Tests.*

---

## Datenschutz-Garantie

| Garantie | Status | Details |
| :--- | :---: | :--- |
| **Kein Bank-Login** | ✅ | Keine Zugangsdaten gespeichert, reine manuelle Eingabe. |
| **Keine Werbung** | ✅ | Klare Oberfläche ohne kommerzielle Ablenkung. |
| **Keine Tracker** | ✅ | 100 % lokale Speicherung in Room DB. |
| **Reproduzierbarer FOSS-Build** | ✅ | FOSS-Variante baut ohne proprietäre SDKs. |

---

## Architektur-Überblick

- **Stack**: Kotlin, Jetpack Compose, Material 3, Coroutines, Flow, Room, Glance Widgets.
- **Zwei Flavors**:
  - `foss`: 100 % Open Source, null Analytics, null Firebase.
  - `play`: Optionales Google Play Billing, optionales Firebase Auth + isolierter Cloud Sync und Firebase AI Logic (`src/play/`).
- **Engine**: Reine Kotlin-`BigDecimal`-Tilgungsengine für mehrere Kredite.

---

## Aus dem Quellcode kompilieren

```bash
git clone https://github.com/maansinghsidhu/debt-thaw.git
cd debt-thaw
./gradlew assembleFossDebug
./gradlew assembleFossRelease
```

---

## Lizenz

Lizenziert unter der Apache License, Version 2.0. Details siehe [LICENSE](../../LICENSE).
