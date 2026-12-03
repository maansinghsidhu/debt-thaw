# DebtThaw (데트쏘)

> **은행 로그인 없는 오프라인 스노우볼·애벌랜치 및 주택담보대출 추가 상환 플래너.**

> **언어:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | **한국어** | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](../../LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2026%2B)-green.svg)]()
[![FOSS](https://img.shields.io/badge/FOSS-100%25%20Open%20Source-orange.svg)](https://github.com/maansinghsidhu/debt-thaw)

DebtThaw는 검증된 스노우볼 및 애벌랜치 상환 전략을 통해 사용자가 부채를 효율적으로 정복할 수 있도록 설계된 프라이버시 우선, 오프라인 우선 Android 개인 금융 앱입니다.

---

## 무료 vs Pro 기능 비교

| 기능 | 무료 티어 | DebtThaw Pro |
| :--- | :---: | :---: |
| **오프라인 부채 및 계좌** | 무제한 (은행 로그인 없음) | 무제한 |
| **스노우볼 vs 애벌랜치** | 나란히 비교 | 사용자 지정 정렬 & 격주 가속 |
| **상환 차트 및 스케줄** | 이중 곡선 전망 차트 | 전체 PDF & CSV 내보내기 |
| **위젯 및 바로가기** | Glance 홈 화면 위젯 | 앱 바로가기 |
| **추가 납부 시뮬레이터** | 기본 예산 | 인터랙티브 슬라이더 & 여유자금 |
| **백업 및 보안** | 로컬 저장소 | AES-256-GCM 암호화 백업 |
| **AI 전략가** | 규칙 기반 오프라인 엔진 | Gemini AI 통합 (`src/play/`) |

*참고: DebtThaw 설정에는 구매 전 모든 Pro 기능을 로컬에서 테스트할 수 있는 무료 ↔ Pro 미리보기 전환기가 내장되어 있습니다.*

---

## 개인정보 보호 보증

| 보증 항목 | 상태 | 세부 정보 |
| :--- | :---: | :--- |
| **은행 로그인 제로** | ✅ | 인증 정보 저장 없음, 수동 입력만 지원. |
| **광고 제로** | ✅ | 상업적 방해 없는 깔끔한 UI. |
| **추적기 제로** | ✅ | Room DB에 100% 오프라인 보관. |
| **재현 가능한 FOSS 빌드** | ✅ | FOSS 플레이버는 독점 SDK 없이 빌드. |

---

## 아키텍처 개요

- **스택**: Kotlin, Jetpack Compose, Material 3, Coroutines, Flow, Room, Glance Widgets
- **듀얼 플레이버**:
  - `foss`: 100% 오픈소스, 분석 제로, Firebase 제로.
  - `play`: 선택적 Google Play 결제, 선택적 Firebase Auth + 격리된 클라우드 동기화 및 Firebase AI Logic (`src/play/`).
- **엔진**: 순수 Kotlin `BigDecimal` 다중 부채 상환 엔진.

---

## 소스에서 빌드

```bash
git clone https://github.com/maansinghsidhu/debt-thaw.git
cd debt-thaw
./gradlew assembleFossDebug
./gradlew assembleFossRelease
```

---

## 라이선스

Apache License, Version 2.0에 따라 라이선스가 부여됩니다. 자세한 내용은 [LICENSE](../../LICENSE)를 참조하세요.
