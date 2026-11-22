# 구조 변경 리팩터링 스킬 만들기

- 작성일: 2026-11-22
- 종류: 스킬 추가 (`.claude/skills/`와 문서만 바꾼다. `src/main`, `src/test`는 고치지 않는다)

## 이번에 할 작업

지금까지 구조 변경을 하며 정한 규칙과 순서를 `.claude/skills/structural-refactor/SKILL.md`로 만든다. `docs/work/task.md` C의 작업 단위 하나를 받아 끝까지(폴더 만들기, 코드 고치기, 인수 테스트, 기록, 커밋) 진행하는 스킬이다.

## 작업 목록

- [x] 지금까지 정한 규칙을 모은다: `AGENTS.md`, `docs/work/task.md`(A의 지킬 것, B, C의 쪼갠 기준, 0-2 결정), 1-1, 1-2, 10-4 작업 기록, 기존 스킬 `.claude/skills/acceptance-test/SKILL.md`의 형식
- [x] 이번 대화에서 생긴 실수를 다시 하지 않도록 기준에 넣는다
- [x] `SKILL.md`를 쓴다. 가운뎃점, 화살표는 쓰지 않는다
- [x] 커밋한다

## 결과

| 항목 | 내용 |
|---|---|
| 만든 파일 | `.claude/skills/structural-refactor/SKILL.md` |
| 부르는 법 | `/structural-refactor 1-3` (사용자만 실행할 수 있다) |
| 점검 | 가운뎃점, 화살표, 대시 기호가 없는 것을 확인했다. 내용을 두 번 읽었다 |
| 인수 테스트 | 코드를 바꾸지 않아서 실행하지 않았다 |
| 커밋 | `feat: 구조 변경 리팩터링 스킬 추가` |
