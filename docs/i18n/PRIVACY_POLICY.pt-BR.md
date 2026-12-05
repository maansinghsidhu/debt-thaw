# DebtThaw — Política de Privacidade

**Última atualização:** 2026-12-03 · **ID do pacote:** `io.appfactory.debtthaw`

> **Idiomas:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | **Português (Brasil)** | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Offline primeiro e zero logins bancários
O DebtThaw nunca solicita credenciais bancárias, números de conta ou agregadores financeiros de terceiros. Todas as dívidas, pagamentos, aportes e tabelas de amortização são calculados e armazenados **100% localmente** no dispositivo em banco SQLite (Room).

## 2. Zero anúncios e zero rastreadores
O DebtThaw não contém **nenhum SDK de anúncios**, **nenhuma análise comportamental** e **nenhuma biblioteca de rastreamento de terceiros**.

## 3. Modo offline de código aberto (Variante `foss`)
A compilação `foss` de código aberto (F-Droid, IzzyOnDroid e GitHub Releases) declara **zero permissão `INTERNET`**. Seu registro de dívidas, simulações e backups criptografados AES-256-GCM ficam estritamente no aparelho.

## 4. Sincronização na nuvem opcional (Variante `play`)
O login é estritamente opcional. Se você entrar com Google ou E-mail na edição Google Play, sua conta fica isolada no tenant dedicado do DebtThaw (`debt-thaw-68ldq`) e seus backups (criptografados em trânsito e em repouso) são armazenados apenas sob seu ID no banco Firestore dedicado (`debt-thaw`). Você pode sair com um toque ou excluir permanentemente sua conta e dados da nuvem em **Ajustes** ou pelo [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#debt-thaw).

Consulte também a [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#debt-thaw).

## 5. Controle local e portabilidade de dados
Você mantém controle total dos seus dados:
- Exporte e restaure **backups criptografados AES-256-GCM** (`.dtvault`) ou tabelas PDF/CSV pelo aplicativo.
- Limpe arquivos temporários do cache com um toque.
- Apague todos os dados locais ou exclua permanentemente sua conta na nuvem em **Ajustes**.

## 6. Aviso educacional e de planejamento
O DebtThaw fornece cálculos matemáticos de bola de neve, avalanche e refinanciamento apenas para planejamento pessoal — **não** constitui aconselhamento financeiro, tributário ou jurídico. Sempre confirme valores e condições diretamente com seus credores.
