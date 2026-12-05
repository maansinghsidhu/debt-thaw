# DebtThaw — Política de Privacidad

**Última actualización:** 2026-12-03 · **ID de paquete:** `io.appfactory.debtthaw`

> **Idiomas:** [English](../../PRIVACY_POLICY.md) | **Español** | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Sin conexión primero y cero accesos bancarios
DebtThaw nunca solicita credenciales bancarias, números de cuenta ni agregadores financieros de terceros. Todas las deudas, registros de pagos, abonos extraordinarios y tablas de amortización se calculan y guardan **100 % localmente** en tu dispositivo mediante SQLite (Room).

## 2. Cero anuncios y cero rastreadores
DebtThaw no contiene **ningún SDK publicitario**, **ninguna analítica de comportamiento** ni **bibliotecas de seguimiento de terceros**.

## 3. Modo sin conexión de código abierto (Variante `foss`)
La compilación de código abierto `foss` (distribuida en F-Droid, IzzyOnDroid y GitHub Releases) declara **cero permiso `INTERNET`**. Tu libro de deudas, simulaciones y copias cifradas AES-256-GCM permanecen estrictamente en tu dispositivo.

## 4. Sincronización en la nube opcional (Variante `play`)
El inicio de sesión es estrictamente opcional. Si eliges iniciar sesión con Google o correo en la compilación de Google Play, tu cuenta queda aislada en el entorno de autenticación de DebtThaw (`debt-thaw-68ldq`) y tus copias (cifradas en tránsito y en reposo) se guardan únicamente bajo tu ID en la base de datos Firestore dedicada (`debt-thaw`). Puedes cerrar sesión en un toque o eliminar permanentemente tu cuenta y datos en la nube desde **Ajustes** o mediante el [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#debt-thaw).

Consulta también la [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#debt-thaw).

## 5. Control de almacenamiento local y portabilidad
Conservas la propiedad total de tus datos en todo momento:
- Exporta y restaura **copias cifradas AES-256-GCM** (`.dtvault`) o tablas PDF/CSV imprimibles desde la app.
- Limpia archivos temporales de exportación con un toque.
- Borra todos los registros locales o elimina permanentemente tu cuenta en la nube desde **Ajustes**.

## 6. Aviso informativo
DebtThaw ofrece cálculos matemáticos de bola de nieve, avalancha y refinanciación solo con fines de planificación personal — **no** constituye asesoría financiera, fiscal ni legal. Verifica siempre saldos, TAE y condiciones directamente con tus prestamistas.
