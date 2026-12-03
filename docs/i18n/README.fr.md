# DebtThaw

> **Planificateur de remboursement de dettes hors ligne sans connexion bancaire : boule de neige, avalanche et paiements anticipés.**

> **Langues :** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | **Français** | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![Licence](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](../../LICENSE)
[![Plateforme](https://img.shields.io/badge/Platform-Android%20(API%2026%2B)-green.svg)]()
[![FOSS](https://img.shields.io/badge/FOSS-100%25%20Open%20Source-orange.svg)](https://github.com/maansinghsidhu/debt-thaw)

DebtThaw est une application Android de finances personnelles axée sur la confidentialité et le hors-ligne, conçue pour vous aider à éliminer vos dettes grâce aux stratégies boule de neige et avalanche.

---

## Fonctionnalités : Gratuit vs Pro

| Fonctionnalité | Gratuit | DebtThaw Pro |
| :--- | :---: | :---: |
| **Dettes et comptes hors ligne** | Illimités (zéro accès bancaire) | Illimités |
| **Boule de Neige vs Avalanche** | Comparaison côte à côte | Ordre personnalisé et bimensuel |
| **Graphiques et amortissement** | Graphique à double courbe | Export complet PDF et CSV |
| **Widgets et raccourcis** | Widget Glance sur l'écran d'accueil | Raccourcis d'application |
| **Simulateur de paiement extra** | Budget de base | Curseur interactif et rentrées extra |
| **Sauvegarde et sécurité** | Stockage local | Sauvegarde AES-256-GCM chiffrée |
| **Stratège IA** | Moteur heuristique hors ligne | Intégration Gemini AI (`src/play/`) |

*Remarque : DebtThaw inclut un sélecteur Gratuit ↔ Pro dans Réglages pour tester toutes les fonctions Pro localement.*

---

## Garantie de confidentialité

| Garantie | Statut | Détails |
| :--- | :---: | :--- |
| **Zéro connexion bancaire** | ✅ | Aucun identifiant stocké, saisie manuelle uniquement. |
| **Zéro publicité** | ✅ | Interface épurée sans distraction commerciale. |
| **Zéro traceur** | ✅ | Conservation 100 % hors ligne dans Room DB. |
| **Build FOSS reproductible** | ✅ | Variante FOSS compilée sans SDK propriétaire. |

---

## Architecture

- **Stack** : Kotlin, Jetpack Compose, Material 3, Coroutines, Flow, Room, Glance Widgets.
- **Double variante** :
  - `foss` : 100 % open source, zéro analytique, zéro Firebase.
  - `play` : Facturation Google Play optionnelle, Firebase Auth + Sync cloud isolée optionnelle et Firebase AI Logic (`src/play/`).
- **Moteur** : Moteur d'amortissement multi-dettes en Kotlin pur avec `BigDecimal`.

---

## Compiler depuis les sources

```bash
git clone https://github.com/maansinghsidhu/debt-thaw.git
cd debt-thaw
./gradlew assembleFossDebug
./gradlew assembleFossRelease
```

---

## Licence

Sous licence Apache, Version 2.0. Voir [LICENSE](../../LICENSE) pour plus de détails.
