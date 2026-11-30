# src/test/java의 빈 폴더 표시 지우기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 9-4
- 작성일: 2026-11-22
- 종류: 구조 변경, 불필요 코드 제거 (작동은 바꾸지 않는다)

## 이번에 할 작업

`src/test/java/gift/.gitkeep`을 지운다. 빈 폴더를 git에 남기려고 넣은 파일인데, 이제 이 폴더에 인수 테스트 코드(`acceptance/`)가 있어서 필요 없다.

## 지우기 전에 확인한 근거

| 확인할 것 | 결과 |
|---|---|
| 주변 주석이나 TODO에 의도가 있는가 | 없음. 파일이 비어 있다 |
| `git blame`으로 누가 왜 추가했는가 | `55ca9e4` (2026-02-18, "feat: set up the project"). 테스트 코드가 없던 때 폴더를 남기려고 넣은 것으로 보인다 |
| 4단계(작동 변경)와 충돌하지 않는가 | 충돌하지 않는다 |
| 쓰는 곳이 있는가 | 없음 |

## 작업 목록

- [x] `src/test/java/gift/.gitkeep`을 지운다. 폴더는 테스트 코드가 있어서 그대로 남는다.
- [x] 빌드와 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 확인: `./gradlew build -x test`, 인수 테스트 전체

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 것 | `src/test/java/gift/.gitkeep` 지움(0바이트). 폴더에는 `acceptance/`가 남아 있다 |
| 빌드 | `.\gradlew.bat build -x test --rerun-tasks`: `BUILD SUCCESSFUL`, 3.7초 |
| 인수 테스트 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks`: 59개 중 통과 59, 실패 0, 15.7초 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 테스트 폴더의 빈 폴더 표시 제거 (구조 변경)` |
