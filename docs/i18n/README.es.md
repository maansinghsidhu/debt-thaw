# DebtThaw

> **Planificador de pago de deudas sin conexión y sin inicio de sesión bancario: bola de nieve, avalancha y pagos extra de hipoteca.**

> **Idiomas:** [English](../../README.md) | **Español** | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![Licencia](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](../../LICENSE)
[![Plataforma](https://img.shields.io/badge/Platform-Android%20(API%2026%2B)-green.svg)]()
[![FOSS](https://img.shields.io/badge/FOSS-100%25%20Open%20Source-orange.svg)](https://github.com/maansinghsidhu/debt-thaw)

DebtThaw es una aplicación Android de finanzas personales enfocada en la privacidad y el funcionamiento sin conexión, diseñada para ayudarte a salir de deudas mediante estrategias probadas de bola de nieve y avalancha.

---

## Desglose de funciones: Gratis vs. Pro

| Función | Nivel Gratis | DebtThaw Pro |
| :--- | :---: | :---: |
| **Deudas y cuentas sin conexión** | Ilimitadas (cero acceso bancario) | Ilimitadas |
| **Bola de Nieve vs. Avalancha** | Comparación lado a lado | Orden personalizado y pago quincenal |
| **Gráficos y amortización** | Gráfico de horizonte dual | Exportación completa PDF y CSV |
| **Widgets y accesos directos** | Widget Glance en pantalla de inicio | Accesos directos de la app |
| **Simulador de pago extra** | Presupuesto básico | Deslizador interactivo y abonos extra |
| **Copia de seguridad** | Almacenamiento local | Copia cifrada AES-256-GCM con contraseña |
| **Estratega IA** | Motor heurístico sin conexión | Integración Gemini AI (`src/play/`) |

*Nota: DebtThaw incluye un selector Gratis ↔ Pro en Ajustes para probar todas las funciones Pro localmente antes de desbloquear.*

---

## Garantía de privacidad

| Garantía | Estado | Detalles |
| :--- | :---: | :--- |
| **Sin inicio de sesión bancario** | ✅ | Sin almacenamiento de credenciales, entrada manual únicamente. |
| **Sin anuncios** | ✅ | Interfaz limpia sin distracciones comerciales. |
| **Sin rastreadores** | ✅ | Retención 100 % sin conexión en Room DB. |
| **Compilación FOSS reproducible** | ✅ | La variante FOSS se compila sin SDKs propietarios. |

---

## Arquitectura

- **Stack**: Kotlin, Jetpack Compose, Material 3, Coroutines, Flow, Room, Glance Widgets.
- **Doble variante**:
  - `foss`: 100 % código abierto, cero analíticas, cero Firebase.
  - `play`: Facturación opcional de Google Play, Firebase Auth + Sync en la nube aislada opcional y Firebase AI Logic (`src/play/`).
- **Motor**: Motor de amortización multideuda en Kotlin puro con `BigDecimal`.

---

## Compilar desde el código fuente

```bash
git clone https://github.com/maansinghsidhu/debt-thaw.git
cd debt-thaw
./gradlew assembleFossDebug
./gradlew assembleFossRelease
```

---

## Licencia

Licenciado bajo la Licencia Apache, Versión 2.0. Consulta [LICENSE](../../LICENSE) para más detalles.
