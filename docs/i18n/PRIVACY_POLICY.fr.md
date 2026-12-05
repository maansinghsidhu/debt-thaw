# DebtThaw — Politique de Confidentialité

**Dernière mise à jour :** 2026-12-03 · **ID de paquet :** `io.appfactory.debtthaw`

> **Langues :** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | **Français** | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Hors ligne d'abord et zéro connexion bancaire
DebtThaw ne demande jamais d'identifiants bancaires, de numéros de compte ni d'agrégateurs financiers tiers. Toutes les dettes, paiements, rentrées et tableaux d'amortissement sont calculés et stockés **100 % localement** dans une base SQLite (Room).

## 2. Zéro publicité et zéro traceur
DebtThaw ne contient **aucun SDK publicitaire**, **aucune analyse comportementale** ni **aucune bibliothèque de suivi tierce**.

## 3. Mode hors ligne open source (Variante `foss`)
La version open source `foss` (F-Droid, IzzyOnDroid et GitHub Releases) déclare **zéro permission `INTERNET`**. Votre registre de dettes, vos simulations et vos sauvegardes chiffrées AES-256-GCM restent strictement sur votre appareil.

## 4. Synchronisation cloud optionnelle (Variante `play`)
La connexion est strictement optionnelle. Si vous vous connectez avec Google ou E-mail dans la version Google Play, votre compte est isolé sur le tenant d'authentification DebtThaw (`debt-thaw-68ldq`) et vos sauvegardes (chiffrées en transit et au repos) sont stockées uniquement sous votre identifiant dans la base Firestore dédiée (`debt-thaw`). Vous pouvez vous déconnecter ou supprimer définitivement votre compte cloud à tout moment dans **Réglages** ou via le [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#debt-thaw).

Consultez également la [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#debt-thaw).

## 5. Contrôle local et portabilité des données
Vous gardez la pleine propriété de vos données :
- Exportez et restaurez des **sauvegardes chiffrées AES-256-GCM** (`.dtvault`) ou des tableaux PDF/CSV depuis l'application.
- Videz les fichiers d'export temporaires en un geste.
- Effacez toutes les données locales ou supprimez votre compte cloud depuis **Réglages**.

## 6. Avertissement éducatif
DebtThaw fournit des calculs mathématiques boule de neige, avalanche et refinancement à des fins de planification personnelle uniquement — et **non** un conseil financier, fiscal ou juridique. Vérifiez toujours les soldes et conditions auprès de vos prêteurs.
