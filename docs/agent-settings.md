# 에이전트 설정 관리

불티 프로젝트는 Claude와 Codex가 같은 개발 규칙을 사용하면서 도구별 작업 절차만 따로 관리한다.

## 파일 구조

| 목적 | 기준 위치 | 설명 |
|---|---|---|
| 공통 개발 규칙 | `docs/agent-guidelines.md` | 두 에이전트가 함께 읽는 단일 기준 문서 |
| Claude 연결 | `CLAUDE.md` | 공통 규칙을 가져오고 Claude 스킬 위치를 안내 |
| Codex 연결 | `AGENTS.md` | 공통 규칙과 경로별 규칙을 안내 |
| 경로별 규칙 | `.claude/rules/` | Claude는 경로에 따라 자동 적용, Codex는 `AGENTS.md` 안내에 따라 읽음 |
| Claude 스킬 | `.claude/skills/` | Claude 도구와 경로에 맞춘 작업 절차 |
| Codex 스킬 | `.agents/skills/` | Codex 도구와 경로에 맞춘 작업 절차 |
| Claude 훅 | `.claude/settings.json` | 커밋 전에 AppTracker 변경 검사 |
| Codex 훅 | `.codex/hooks.json` | 같은 검사 스크립트를 `PreToolUse`에서 실행 |

## 규칙 변경 방법

1. 모든 작업에 적용되는 내용은 `docs/agent-guidelines.md`만 수정한다.
2. 특정 경로에만 적용되는 내용은 알맞은 `.claude/rules/*.md`를 수정한다.
3. 작업 순서나 자동화가 달라지면 같은 이름의 Claude·Codex 스킬을 함께 검토한다.
4. 도구 이름과 파일 경로만 각 환경에 맞게 두고 목적·안전 조건·완료 조건은 같게 유지한다.

## Codex 스킬

- 팀 공유 스킬은 `.agents/skills/<이름>/SKILL.md`에 둔다.
- 프로젝트 스킬에서 `.Codex/` 또는 개인 홈 디렉터리의 절대 경로를 사용하지 않는다.
- 스킬의 보조 스크립트는 해당 스킬 폴더 안의 상대 경로로 실행한다.
- `boolti-release`는 이전 통합 호출을 현재의 릴리즈·배포 전용 스킬로 연결하는 호환 스킬이다.

## AppTracker 커밋 검사

Claude와 Codex 모두 `.claude/hooks/check-apptracker-before-commit.sh`를 실행한다.

- `common/tracker/` 변경 감지
- Kotlin 변경에서 `AppTracker.` 또는 `trackEvent(` 추가 감지
- 관련 변경이면 `boolti-mixpanel-validator` 실행을 안내하고 커밋 차단
- 검증 완료 또는 불필요한 변경이면 `SKIP_APPTRACKER_CHECK=1`로 다시 시도 가능

Codex 프로젝트 훅은 처음 받거나 내용이 바뀌면 사용자가 `/hooks`에서 검토하고 신뢰해야 한다. 신뢰하기 전에는 훅이 실행되지 않을 수 있다.

## 로컬 설정과 비밀 정보

다음 항목은 Git에 넣지 않는다.

- `.claude/settings.local.json`
- 개인 기억과 개인 권한
- API 키와 인증 정보
- `local.properties`, `keystore.properties`, `app/google-services.json`의 실제 내용

이 설정을 받기 전에 로컬에만 있던 `AGENTS.md`, `.agents/`, `.codex/hooks.json`, `.codex/hooks/`가 있으면 Git 업데이트가 막힐 수 있다. 저장소 버전과 내용을 비교한 뒤 로컬 복사본을 백업하거나 삭제한다. 삭제는 필요한 내용을 옮기고 소유자가 승인한 뒤 진행한다. 저장소 파일로 바꾸기 전에는 개인 절대 경로와 비밀 값이 없는지 확인한다.

## 확인 명령

```bash
# 공통 문서 연결
grep -n 'docs/agent-guidelines.md' CLAUDE.md AGENTS.md

# Codex 전용 경로 오류와 Claude 전용 도구 표현 확인
grep -R -nE '\.Codex|\.claude/skills|AskUserQuestion' .agents/skills

# 스킬 누락 확인
for skill in .claude/skills/*/SKILL.md; do
  name="$(basename "$(dirname "$skill")")"
  test -f ".agents/skills/$name/SKILL.md" || echo "missing: $name"
done

# JSON과 셸 문법 확인
python3 -m json.tool .codex/hooks.json >/dev/null
bash -n .claude/hooks/check-apptracker-before-commit.sh
find .agents/skills -path '*/scripts/*.sh' -exec bash -n {} \;
```
