# Kotlin 빈 폴더 표시 지우기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 9-3-3
- 작성일: 2026-11-22
- 종류: 구조 변경, 불필요 코드 제거 (작동은 바꾸지 않는다)

## 이번에 할 작업

Kotlin 소스를 둘 빈 폴더를 git에 남기려고 넣은 `src/main/kotlin/gift/.gitkeep`, `src/test/kotlin/gift/.gitkeep`을 지운다. 9-3-1에서 Kotlin 플러그인을 지워서 이 폴더는 더 이상 소스 폴더가 아니다.

## 지우기 전에 확인한 근거

| 확인할 것 | 결과 |
|---|---|
| 주변 주석이나 TODO에 의도가 있는가 | 없음. 두 파일은 비어 있다 |
| `git blame`으로 누가 왜 추가했는가 | `55ca9e4` (2026-02-18, "feat: set up the project"). 이유는 적혀 있지 않다 |
| 4단계(작동 변경)와 충돌하지 않는가 | 충돌하지 않는다 |
| 쓰는 곳이 있는가 | 없음. 두 폴더에는 `.gitkeep` 말고 파일이 없다 |
| 지우기로 한 근거 | 사용자 결정 (2026-11-22, 9-1 결과) |

## 작업 목록

- [x] 두 `.gitkeep`을 지우고, 비게 되는 `src/main/kotlin`, `src/test/kotlin` 폴더도 지운다.
- [x] 빌드와 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 확인: `./gradlew build -x test`, 인수 테스트 전체

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 것 | `src/main/kotlin/gift/.gitkeep`, `src/test/kotlin/gift/.gitkeep` 지움(둘 다 0바이트). 비게 된 `src/main/kotlin`, `src/test/kotlin` 폴더도 지움 |
| 빌드 | `.\gradlew.bat build -x test --rerun-tasks`: `BUILD SUCCESSFUL`, 4초 |
| 인수 테스트 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks`: 59개 중 통과 59, 실패 0, 15.1초 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 쓰지 않는 Kotlin 소스 폴더 표시 제거 (구조 변경)` |
