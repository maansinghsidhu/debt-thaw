# DebtThaw — プライバシーポリシー

**最終更新日:** 2026-12-03 · **パッケージ ID:** `io.appfactory.debtthaw`

> **言語:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | **日本語** | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. オフライン優先＆銀行ログイン不要
DebtThaw は銀行の認証情報、口座番号、外部金融アグリゲータへのログインを一切要求しません。すべての債務アカウント、返済記録、臨時返済、償還スケジュールは端末内の SQLite (Room) データベースに **100% ローカル** で計算・保存されます。

## 2. 広告ゼロ＆トラッカーゼロ
DebtThaw には **広告 SDK**、**行動分析**、**サードパーティ製トラッキングライブラリ** が一切含まれません。

## 3. オープンソースオフラインモード（`foss` フレーバー）
オープンソース版 `foss` ビルド（F-Droid、IzzyOnDroid、GitHub Releases で配布）は **`INTERNET` 権限を一切宣言しません**。債務台帳、シミュレーション設定、AES-256-GCM 暗号化バックアップは厳密に端末内のみに保存されます。

## 4. 任意のクラウド同期（`play` フレーバー）
アカウントログインは完全に任意です。Google Play 版で Google またはメールでサインインした場合、アカウントは専用認証テナント (`debt-thaw-68ldq`) に隔離され、バックアップ（通信時および保存時に暗号化）は専用 Firestore データベース (`debt-thaw`) のユーザー ID 配下にのみ保存されます。**設定** からワンタップでログアウトしたり、[Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#debt-thaw) またはアプリ内の設定からクラウドアカウントと同期データを完全に削除したりできます。

詳細な法的開示については [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#debt-thaw) をご覧ください。

## 5. ローカルストレージ管理とデータポータビリティ
データは常にユーザーご自身の管理下にあります：
- **AES-256-GCM 暗号化バックアップ** (`.dtvault`) や印刷用 PDF/CSV スケジュールをアプリから直接出力・復元できます。
- 一時的な出力キャッシュをワンタップで削除できます。
- **設定** からすべてのローカル債務データを消去、またはクラウドアカウントを永久削除できます。

## 6. 教育・計画目的の免責事項
DebtThaw が提供するスノーボール・アバランチ・借り換え損益分岐計算は個人計画のみを目的としており、金融・税務・法律上の助言では**ありません**。最終的な残高や条件は必ず金融機関に直接ご確認ください。
