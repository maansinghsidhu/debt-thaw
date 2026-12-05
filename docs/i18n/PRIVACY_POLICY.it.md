# DebtThaw — Informativa sulla Privacy

**Ultimo aggiornamento:** 2026-12-03 · **ID pacchetto:** `io.appfactory.debtthaw`

> **Lingue:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | **Italiano** | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Offline-first e zero accessi bancari
DebtThaw non richiede mai credenziali bancarie, numeri di conto o aggregatori finanziari di terze parti. Tutti i conti di debito, pagamenti, versamenti extra e piani di ammortamento vengono calcolati e salvati **100% in locale** sul dispositivo in un database SQLite (Room).

## 2. Zero pubblicità e zero tracker
DebtThaw non contiene **SDK pubblicitari**, **analisi comportamentali** né **librerie di tracciamento di terze parti**.

## 3. Modalità offline Open Source (Flavor `foss`)
La build open source `foss` (distribuita su F-Droid, IzzyOnDroid e GitHub Releases) dichiara **zero permessi `INTERNET`**. Il tuo registro debiti, simulazioni e backup cifrati AES-256-GCM restano esclusivamente sul dispositivo.

## 4. Sync Cloud opzionale (Flavor `play`)
L'accesso è strettamente opzionale. Se scegli di accedere con Google o E-mail nella versione Google Play, il tuo account è isolato nel tenant dedicato (`debt-thaw-68ldq`) e i backup (cifrati in transito e a riposo) sono salvati solo sotto il tuo ID nel database Firestore dedicato (`debt-thaw`). Puoi disconnetterti o eliminare definitivamente l'account cloud in qualsiasi momento da **Impostazioni** o tramite l'[Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#debt-thaw).

Consulta anche la [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#debt-thaw).

## 5. Controllo locale e portabilità dei dati
Mantieni il pieno controllo dei tuoi dati:
- Esporta e ripristina **backup cifrati AES-256-GCM** (`.dtvault`) o piani PDF/CSV dall'app.
- Svuota i file temporanei della cache con un tocco.
- Cancella i dati locali o elimina l'account cloud da **Impostazioni**.

## 6. Esclusione di responsabilità
DebtThaw fornisce calcoli matematici di palla di neve, valanga e surroga solo per pianificazione personale — **non** costituisce consulenza finanziaria, fiscale o legale. Verifica sempre gli importi direttamente con i tuoi istituti.
