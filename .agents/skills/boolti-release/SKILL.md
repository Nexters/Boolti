---
name: boolti-release
description: 불티의 이전 통합 릴리즈 요청을 현재 전용 스킬로 연결한다. "릴리즈 준비해줘", "테스터 배포해줘", "릴리즈 마무리해줘"처럼 시작·배포·마무리 단계가 섞인 요청에 트리거. 실제 작업은 boolti-release-start, boolti-distribution, boolti-release-finish 중 알맞은 스킬을 따른다.
---

# 불티 릴리즈 호환 라우터

이 스킬은 이전 통합 호출을 현재의 단계별 릴리즈 흐름으로 연결한다. 버전 변경, 빌드, 업로드, 병합을 자체 절차로 다시 정의하지 않는다.

## 단계 선택

| 사용자 의도 | 사용할 스킬 |
|---|---|
| 정기 릴리즈 브랜치와 PR 생성 | `boolti-release-start` |
| 테스터 빌드·릴리즈 노트·App Distribution 배포 | `boolti-distribution` |
| 출시 뒤 main 병합·태그·GitHub Release·develop 역병합 | `boolti-release-finish` |
| 시작한 정기 릴리즈 취소 | `boolti-release-cancel` |
| 운영 긴급 수정 | `boolti-hotfix-start`, `boolti-hotfix-finish`, `boolti-hotfix-cancel` |

## 진행 방법

1. 현재 브랜치, 열린 릴리즈 PR, 태그를 읽어 릴리즈 단계를 확인한다.
2. 요청만으로 단계가 명확하면 해당 전용 스킬을 읽고 그대로 따른다.
3. 시작·배포·마무리 중 어느 단계인지 모호하면 사용자에게 한 번 질문한다.
4. 두 단계 이상을 요청하면 각 전용 스킬의 차단 조건과 승인 지점을 순서대로 지킨다.

## 금지

- `develop`이나 `main`에서 직접 버전을 바꾸거나 배포하지 않는다.
- 전용 스킬의 승인, 검증, 브랜치 조건을 생략하지 않는다.
- `versionCode`를 직접 수정하지 않는다. `versionName`과 `app/app-version.gradle` 규칙을 따른다.
- 사용자 승인 없이 커밋·푸시·PR 생성·병합·태그·배포를 실행하지 않는다.
