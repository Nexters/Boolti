# 불티 공통 개발 규칙

Claude와 Codex가 함께 사용하는 프로젝트 규칙이다. 도구별 연결 파일에 내용을 복제하지 않는다.

## 프로젝트 개요

- 밴드 공연 등록·예매·QR 입장 관리 Android 앱
- Jetpack Compose, Hilt, 멀티 모듈 클린 아키텍처 사용
- Play Store: https://play.google.com/store/apps/details?id=com.nexters.boolti
- App Store: https://apps.apple.com/kr/app/%EB%B6%88%ED%8B%B0/id6476589322
- Host web: https://boolti.in

## 모듈과 의존 방향

- `app/`: 애플리케이션과 의존성 주입 설정
- `domain/`: 모델, Repository 인터페이스, UseCase. 순수 Kotlin
- `data/`: API, DB, DataSource, Repository 구현
- `presentation/`: Jetpack Compose UI
- `tosspayments/`: 결제 연동
- `common/logger/`, `common/tracker/`: 공통 로그와 사용자 행동 기록
- 의존 방향: `presentation → domain ← data`
- 기능별 패키지: `presentation/screen/<기능>/`

작업 경로별 세부 규칙도 함께 읽는다.

- 빌드: `.claude/rules/build.md`
- Data·Domain: `.claude/rules/data-domain.md`
- Presentation: `.claude/rules/presentation.md`
- 테스트: `.claude/rules/testing.md`

## API

- 새 API 구현 전 Swagger 확인: https://dev.api.boolti.in/v3/api-docs/app
- `papi` 경로는 인증 불필요
- `api` 경로는 Bearer 토큰 필요
- Request·Response DTO를 Swagger 명세와 일치시킨다.

## 빌드와 테스트

```bash
./gradlew btTest
./gradlew koverHtmlReportUnit
./gradlew assembleDebug
```

- 테스트: Kotest + MockK
- 테스트는 분기, 계산, 상태 전이, 에러 처리, 데이터 변환처럼 틀리기 쉬운 로직에 작성한다.
- 값만 전달하는 위임, 단순 getter·data class, 라이브러리 자체 동작에는 자명한 테스트를 만들지 않는다.
- Kover 수치는 누락 탐색용이며 수치 상승 자체를 목표로 삼지 않는다.
- 테스트 대상 로직을 바꾼 PR에는 관련 테스트를 함께 넣는다.
- 구현 방식이 아니라 입력에 따른 결과와 상태를 검증한다.
- 실제 네트워크·DB·`delay` 대기에 의존하지 않는다.

## 테스트하기 쉬운 코드

- 의존성은 생성자로 주입한다.
- 상태를 가진 `object`나 전역 상태에 기대지 않는다.
- `Dispatchers.IO`와 `Dispatchers.Default`도 필요한 경우 주입한다.
- 현재 시각과 임의 값은 인자로 받는다.
- 계산·판단 로직은 `Context`, `Uri` 같은 Android 클래스와 분리해 순수 Kotlin으로 둔다.

## 공통 코드 규칙

- `!!` 사용 금지
- 값이 없는 상태를 `"-999"` 같은 가짜 값으로 표현하지 않는다. `null`이나 별도 상태를 쓴다.
- 프로젝트 클래스의 전체 경로 이름을 코드에 직접 쓰지 않고 import로 해결한다.
- 개인 디버그 로그는 커밋 전에 제거한다.
- `runBlocking`은 호출 스레드를 멈추므로 불가피한 경우에만 한시적으로 쓴다.
- 새 유틸을 만들기 전에 각 모듈의 `util` 패키지를 확인한다.
- 처리한 에러는 `Timber.e(e)`로 남긴다. `IOException`·취소 예외 또는 원격 기록이 불필요한 경우 `Timber.w`를 쓴다.

## Git에 포함하지 않는 파일

- `local.properties`: API 키와 환경 설정
- `keystore.properties`: 릴리즈 서명 설정
- `app/google-services.json`: Firebase 설정
- `.claude/settings.local.json`: 개인 권한 설정
- 개인 기억, API 키, 인증 정보, 개인 환경 설정

실제 값은 저장소 문서나 스킬에 기록하지 않는다.

## 커밋

- 형식: `[Boolti-<이슈 번호>] <요약>`
- `feat:`, `fix:` 같은 접두사는 붙이지 않는다.
- 이슈가 없으면 대괄호 없이 요약만 쓴다.
- 이슈 번호는 브랜치 이름에서 가져온다.
- 커밋 대상과 메시지를 사용자에게 보여주고 명시적 승인을 받은 뒤 커밋한다.

## 릴리즈

- 정기 릴리즈: `develop` → `release/<버전>` → `main` → `develop` 역병합
- 핫픽스: `main` → `hotfix/<버전>` → `main` → `develop` 역병합
- 시작·마무리·취소는 `.github/scripts/release/`의 스크립트만 사용한다.
- 버전은 `gradle/libs.versions.toml`의 `versionName`으로 관리한다.
- `versionCode`는 `app/app-version.gradle`이 계산한다.
- 테스터 배포는 `boolti-distribution` 스킬을 쓴다.

## PR

- PR 제목은 `[Boolti-<이슈 번호>] <요약>` 형식으로 작성한다.
- PR에는 마일스톤을 반드시 지정한다.
- PR 생성은 `boolti-create-pr` 스킬을 따른다.

## Firebase

- Analytics, Crashlytics, Cloud Messaging, Remote Config, App Distribution 사용
- Firebase 프로젝트: `boolti-9a521`
- Debug 앱: `1:965765235527:android:fd491b0a5869fc69d30262` (`com.nexters.boolti.debug`)
- Release 앱: `1:965765235527:android:6ed43e2462526efbd30262` (`com.nexters.boolti`)
- App Distribution 그룹: `안드폰-사용자들`
- 디버그 앱은 별도 Firebase 앱으로 등록해 운영 데이터와 분리한다.

## 설정 관리

- 공통 규칙의 기준 문서: `docs/agent-guidelines.md`
- Claude 연결 파일: `CLAUDE.md`
- Codex 연결 파일: `AGENTS.md`
- 경로별 공통 규칙: `.claude/rules/`
- Claude 스킬: `.claude/skills/`
- Codex 스킬: `.agents/skills/`
- Claude 훅: `.claude/settings.json`, `.claude/hooks/`
- Codex 훅: `.codex/hooks.json`

규칙 변경 시 두 연결 파일에 내용을 복제하지 않는다. 도구별 스킬은 같은 목적과 안전 조건을 유지하되 해당 도구의 경로와 호출 방식만 다르게 작성한다.
