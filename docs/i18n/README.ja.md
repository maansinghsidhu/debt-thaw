# DebtThaw (デットソー)

> **銀行ログイン不要のオフライン債務返済プランナー（スノーボール・アバランチ・住宅ローン繰上返済試算対応）。**

> **言語:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | **日本語** | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](../../LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2026%2B)-green.svg)]()
[![FOSS](https://img.shields.io/badge/FOSS-100%25%20Open%20Source-orange.svg)](https://github.com/maansinghsidhu/debt-thaw)

DebtThaw は、スノーボール方式やアバランチ方式などの実績ある返済戦略を用いて、プライバシーを守りながら着実に借金を完済できるよう設計されたオフライン優先の Android パーソナルファイナンスアプリです。

---

## 無料版 vs Pro 機能比較

| 機能 | 無料プラン | DebtThaw Pro |
| :--- | :---: | :---: |
| **オフライン債務・口座管理** | 無制限（銀行ログイン不要） | 無制限 |
| **スノーボール vs アバランチ** | 並列比較 | カスタム順序＆隔週返済 |
| **チャート＆返済表** | 2曲線ペイオフチャート | 全期間 PDF・CSV 出力 |
| **ウィジェット＆ショートカット** | Glance ホーム画面ウィジェット | アプリショートカット |
| **追加返済シミュレーター** | 基本予算 | スライダー＆臨時返済試算 |
| **バックアップ＆セキュリティ** | ローカル保存 | AES-256-GCM パスワード暗号化 |
| **AI ストラテジスト** | ルールベースオフラインエンジン | Gemini AI 連携 (`src/play/`) |

*注：設定画面の 無料 ↔ Pro プレビュー切替により、購入前にすべての Pro 機能をローカルで試用できます。*

---

## プライバシー保証

| 保証項目 | 状態 | 詳細 |
| :--- | :---: | :--- |
| **銀行ログイン不要** | ✅ | 認証情報の保存なし、手入力のみ。 |
| **広告ゼロ** | ✅ | 広告のないクリーンな UI。 |
| **トラッカーゼロ** | ✅ | Room DB による 100% オフライン保持。 |
| **再現可能な FOSS ビルド** | ✅ | FOSS 版は独自 SDK を一切含まずビルド。 |

---

## アーキテクチャ概要

- **技術スタック**: Kotlin, Jetpack Compose, Material 3, Coroutines, Flow, Room, Glance Widgets
- **デュアルフレーバー**:
  - `foss`: 100% オープンソース、解析ゼロ、Firebase ゼロ。
  - `play`: 任意の Google Play 課金、Firebase Auth + 分離クラウド同期、Firebase AI Logic (`src/play/`)。
- **計算エンジン**: 純粋 Kotlin の `BigDecimal` 複数債務償還計算エンジン。

---

## ソースからのビルド

```bash
git clone https://github.com/maansinghsidhu/debt-thaw.git
cd debt-thaw
./gradlew assembleFossDebug
./gradlew assembleFossRelease
```

---

## ライセンス

Apache License, Version 2.0 に基づきライセンスされています。詳細は [LICENSE](../../LICENSE) をご覧ください。
