# DebtThaw — 隐私政策

**最后更新：** 2026-12-03 · **包名：** `io.appfactory.debtthaw`

> **语言：** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | **简体中文** | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. 离线优先与零银行登录
DebtThaw 从不索取银行凭据、账号或第三方金融聚合器登录。所有债务账户、还款记录、单笔资金计划与摊还表均在您设备上的 SQLite (Room) 数据库中 **100% 本地**计算与存储。

## 2. 零广告与零追踪器
DebtThaw 不包含 **任何广告 SDK**、**任何行为分析** 或 **任何第三方追踪库**。

## 3. 开源离线模式（`foss` 变体）
开源 `foss` 构建版本（分发于 F-Droid、IzzyOnDroid 和 GitHub Releases）声明 **零 `INTERNET` 权限**。您的债务账本、模拟设置及 AES-256-GCM 加密保险库备份严格保留在本地设备中。

## 4. 可选云端同步（`play` 变体）
账户登录完全可选。如果您在 Google Play 版本中选择使用 Google 或邮箱登录，您的账户将被隔离在 DebtThaw 专用身份验证租户 (`debt-thaw-68ldq`) 中，且备份（传输中与静态存储均加密）仅保存在专用 Firestore 数据库 (`debt-thaw`) 的您的用户 ID 下。您可随时在 **设置** 中一键退出或通过 [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#debt-thaw) 永久删除云账户及同步数据。

完整隐私披露请参阅 [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#debt-thaw)。

## 5. 本地存储控制与数据可携性
您始终对自己的数据拥有完全控制权：
- 直接在应用内导出与恢复 **AES-256-GCM 加密保险库备份** (`.dtvault`) 或可打印的 PDF/CSV 还款表。
- 一键清理临时导出缓存文件。
- 在 **设置** 中清除所有本地债务记录或永久删除可选云账户。

## 6. 教育与规划免责声明
DebtThaw 提供的滚雪球、雪崩及再融资盈亏平衡数学计算仅用于个人规划，**不构成**财务、税务或法律建议。请务必直接向贷款机构核实准确余额与条款。
