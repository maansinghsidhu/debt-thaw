# DebtThaw

> **Planejador offline de quitação de dívidas bola de neve, avalanche e amortização extra sem login bancário.**

> **Idiomas:** [English](../../README.md) | [Español](README.es.md) | **Português (Brasil)** | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![Licença](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](../../LICENSE)
[![Plataforma](https://img.shields.io/badge/Platform-Android%20(API%2026%2B)-green.svg)]()
[![FOSS](https://img.shields.io/badge/FOSS-100%25%20Open%20Source-orange.svg)](https://github.com/maansinghsidhu/debt-thaw)

O DebtThaw é um aplicativo Android de finanças pessoais com foco em privacidade e funcionamento offline, projetado para ajudar você a quitar dívidas usando as estratégias comprovadas bola de neve e avalanche.

---

## Recursos: Plano Grátis vs. Pro

| Recurso | Plano Grátis | DebtThaw Pro |
| :--- | :---: | :---: |
| **Dívidas e contas offline** | Ilimitadas (zero login bancário) | Ilimitadas |
| **Bola de Neve vs. Avalanche** | Comparação lado a lado | Ordem personalizada e quinzenal |
| **Gráficos e amortização** | Gráfico de horizonte duplo | Exportação completa em PDF e CSV |
| **Widgets e atalhos** | Widget Glance na tela inicial | Atalhos de aplicativo |
| **Simulador de pagamento extra** | Orçamento básico | Controle deslizante e aportes extras |
| **Backup e segurança** | Armazenamento local | Backup AES-256-GCM com senha |
| **Estrategista IA** | Motor heurístico offline | Integração Gemini AI (`src/play/`) |

*Observação: O DebtThaw inclui um alternador Grátis ↔ Pro em Ajustes para testar todos os recursos Pro localmente.*

---

## Garantia de privacidade

| Garantia | Status | Detalhes |
| :--- | :---: | :--- |
| **Zero login bancário** | ✅ | Sem armazenamento de credenciais, apenas entrada manual. |
| **Zero anúncios** | ✅ | Interface limpa sem distrações comerciais. |
| **Zero rastreadores** | ✅ | Retenção 100% offline no Room DB. |
| **Build FOSS reproduzível** | ✅ | Variante FOSS compilada sem SDKs proprietários. |

---

## Visão geral da arquitetura

- **Stack**: Kotlin, Jetpack Compose, Material 3, Coroutines, Flow, Room, Glance Widgets.
- **Variantes**:
  - `foss`: 100% código aberto, zero analytics, zero Firebase.
  - `play`: Cobrança opcional do Google Play, Firebase Auth + Sync na nuvem isolada e Firebase AI Logic (`src/play/`).
- **Motor**: Motor de amortização multidívida em Kotlin puro com `BigDecimal`.

---

## Compilar a partir do código-fonte

```bash
git clone https://github.com/maansinghsidhu/debt-thaw.git
cd debt-thaw
./gradlew assembleFossDebug
./gradlew assembleFossRelease
```

---

## Licença

Licenciado sob a Licença Apache, Versão 2.0. Consulte [LICENSE](../../LICENSE) para detalhes.
