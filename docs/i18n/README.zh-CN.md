# DebtThaw（债务消融）

> **无需银行登录的离线滚雪球、雪崩及房贷额外还款规划器。**

> **语言：** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | **简体中文** | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](../../LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2026%2B)-green.svg)]()
[![FOSS](https://img.shields.io/badge/FOSS-100%25%20Open%20Source-orange.svg)](https://github.com/maansinghsidhu/debt-thaw)

DebtThaw 是一款以隐私和离线体验为核心的 Android 个人财务应用，旨在帮助您通过经过验证的滚雪球与雪崩策略清偿债务。

---

## 免费版 vs Pro 功能对比

| 功能 | 免费版 | DebtThaw Pro |
| :--- | :---: | :---: |
| **离线债务与账户** | 无限（零银行登录） | 无限 |
| **滚雪球 vs 雪崩法** | 并排对比 | 自定义排序与双周加速 |
| **还款曲线与摊还表** | 双曲线地平线图表 | 完整 PDF 与 CSV 导出 |
| **桌面组件与快捷方式** | Glance 桌面小组件 | 应用快捷方式 |
| **额外还款模拟器** | 基础预算 | 交互滑块与单笔资金注入 |
| **备份与安全** | 本地存储 | AES-256-GCM 密码加密备份 |
| **AI 策略师** | 规则驱动离线引擎 | Gemini AI 集成 (`src/play/`) |

*注：DebtThaw 在设置中内置免费版 ↔ Pro 预览切换开关，可在解锁前于本地完整测试所有 Pro 功能。*

---

## 隐私保障

| 保障项 | 状态 | 详情 |
| :--- | :---: | :--- |
| **零银行登录** | ✅ | 不存储任何凭证，仅限手动录入。 |
| **零广告** | ✅ | 纯净界面，无任何商业干扰。 |
| **零追踪器** | ✅ | 100% 离线保存于 Room 数据库。 |
| **可复现 FOSS 构建** | ✅ | FOSS 版本不含任何专有 SDK。 |

---

## 架构概览

- **技术栈**：Kotlin, Jetpack Compose, Material 3, Coroutines, Flow, Room, Glance Widgets。
- **双变体**：
  - `foss`：100% 开源，零统计分析，零 Firebase。
  - `play`：可选 Google Play 计费、可选 Firebase Auth + 隔离云端同步及 Firebase AI Logic (`src/play/`)。
- **核心引擎**：纯 Kotlin `BigDecimal` 多债务摊还计算引擎。

---

## 从源码构建

```bash
git clone https://github.com/maansinghsidhu/debt-thaw.git
cd debt-thaw
./gradlew assembleFossDebug
./gradlew assembleFossRelease
```

---

## 开源许可

依据 Apache License, Version 2.0 授权。详情请参阅 [LICENSE](../../LICENSE)。
