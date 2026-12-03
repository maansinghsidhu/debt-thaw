# DebtThaw

> **Pianificatore offline senza login bancari per estinzione debiti a palla di neve, valanga e pagamenti extra sul mutuo.**

> **Lingue:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | **Italiano** | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![Licenza](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](../../LICENSE)
[![Piattaforma](https://img.shields.io/badge/Platform-Android%20(API%2026%2B)-green.svg)]()
[![FOSS](https://img.shields.io/badge/FOSS-100%25%20Open%20Source-orange.svg)](https://github.com/maansinghsidhu/debt-thaw)

DebtThaw è un'app Android di finanza personale orientata alla privacy e al funzionamento offline, progettata per aiutarti a estinguere i debiti con le strategie Palla di Neve e Valanga.

---

## Funzionalità: Gratis vs. Pro

| Funzionalità | Piano Gratis | DebtThaw Pro |
| :--- | :---: | :---: |
| **Debiti e conti offline** | Illimitati (zero login bancari) | Illimitati |
| **Palla di Neve vs. Valanga** | Confronto fianco a fianco | Ordine personalizzato & bisettimanale |
| **Grafici e ammortamento** | Grafico orizzonte a doppia curva | Export completo PDF e CSV |
| **Widget e scorciatoie** | Widget Glance nella schermata Home | Scorciatoie dell'app |
| **Simulatore pagamenti extra** | Budget di base | Cursore interattivo e extra |
| **Backup e sicurezza** | Archiviazione locale | Backup AES-256-GCM con password |
| **Stratega IA** | Motore euristico offline | Integrazione Gemini AI (`src/play/`) |

*Nota: DebtThaw include un selettore Gratis ↔ Pro nelle Impostazioni per testare tutte le funzioni Pro in locale.*

---

## Garanzia di privacy

| Garanzia | Stato | Dettagli |
| :--- | :---: | :--- |
| **Zero login bancari** | ✅ | Nessuna credenziale memorizzata, solo inserimento manuale. |
| **Zero pubblicità** | ✅ | Interfaccia pulita senza distrazioni commerciali. |
| **Zero tracker** | ✅ | Conservazione 100% offline in Room DB. |
| **Build FOSS riproducibile** | ✅ | La variante FOSS compila senza SDK proprietari. |

---

## Architettura

- **Stack**: Kotlin, Jetpack Compose, Material 3, Coroutines, Flow, Room, Glance Widgets.
- **Doppio flavor**:
  - `foss`: 100% open source, zero analytics, zero Firebase.
  - `play`: Google Play Billing opzionale, Firebase Auth + Cloud Sync isolato e Firebase AI Logic (`src/play/`).
- **Motore**: Motore di ammortamento multi-debito in puro Kotlin con `BigDecimal`.

---

## Compilazione da sorgente

```bash
git clone https://github.com/maansinghsidhu/debt-thaw.git
cd debt-thaw
./gradlew assembleFossDebug
./gradlew assembleFossRelease
```

---

## Licenza

Rilasciato sotto Apache License, Version 2.0. Vedi [LICENSE](../../LICENSE) per i dettagli.
