# DebtThaw — 개인정보 처리방침

**최종 업데이트:** 2026-12-03 · **패키지 ID:** `io.appfactory.debtthaw`

> **언어:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | **한국어** | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. 오프라인 우선 및 은행 로그인 제로
DebtThaw는 은행 자격 증명, 계좌 번호 또는 제3자 금융 연동 로그인을 절대 요구하지 않습니다. 모든 부채 계좌, 납부 기록, 여유자금 및 상환 스케줄은 기기 내 SQLite (Room) 데이터베이스에 **100% 로컬**로 계산되고 저장됩니다.

## 2. 광고 제로 및 추적기 제로
DebtThaw에는 **광고 SDK**, **행동 분석** 및 **제3자 추적 라이브러리**가 전혀 포함되어 있지 않습니다.

## 3. 오픈소스 오프라인 모드 (`foss` 플레이버)
오픈소스 `foss` 빌드(F-Droid, IzzyOnDroid, GitHub Releases 배포)는 **`INTERNET` 권한을 전혀 선언하지 않습니다**. 부채 장부, 시뮬레이션 설정 및 AES-256-GCM 암호화 백업은 기기 내부에만 보관됩니다.

## 4. 선택적 클라우드 동기화 (`play` 플레이버)
계정 로그인은 전적으로 선택 사항입니다. Google Play 빌드에서 Google 또는 이메일로 로그인하면 계정은 DebtThaw 전용 인증 테넌트(`debt-thaw-68ldq`)에 격리되며 백업(전송 중 및 저장 시 암호화)은 전용 Firestore 데이터베이스(`debt-thaw`)의 사용자 ID 아래에만 저장됩니다. **설정**에서 원터치로 로그아웃하거나 [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#debt-thaw)을 통해 클라우드 계정 및 동기화 데이터를 영구 삭제할 수 있습니다.

전체 법적 고지는 [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#debt-thaw)를 참조하세요.

## 5. 로컬 저장소 제어 및 데이터 이동성
사용자는 언제나 데이터의 완전한 소유권을 유지합니다:
- 앱에서 **AES-256-GCM 암호화 백업**(`.dtvault`) 또는 인쇄용 PDF/CSV 스케줄을 직접 내보내고 복원할 수 있습니다.
- 임시 내보내기 캐시 파일을 한 번의 탭으로 삭제할 수 있습니다.
- **설정**에서 모든 로컬 부채 기록을 지우거나 선택적 클라우드 계정을 영구 삭제할 수 있습니다.

## 6. 교육 및 계획 면책 조항
DebtThaw는 개인 계획 목적으로만 수학적 스노우볼, 애벌랜치 및 대환 손익분기점 계산을 제공하며 금융, 세무 또는 법률 자문이 **아닙니다**. 정확한 잔액과 조건은 항상 대출 기관에 직접 확인하시기 바랍니다.
