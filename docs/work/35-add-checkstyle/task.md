# Checkstyle 설정 추가

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 8-5
- 작성일: 2026-11-22
- 종류: 구조 변경, 스타일 정리 (작동은 바꾸지 않는다)

## 이번에 할 작업

Gradle의 `checkstyle` 플러그인과 작은 규칙 묶음을 넣고, 위반 목록만 보고한다. 위반이 있어도 빌드는 실패하지 않게 한다(`isIgnoreFailures = true`). 고치는 것은 8-6에서 규칙마다 한다.

## 작업 목록

- [x] `plugins { }`에 `checkstyle`을 넣고, `checkstyle { toolVersion; isIgnoreFailures = true }`을 둔다.
- [x] `config/checkstyle/checkstyle.xml`을 만든다. 규칙은 "정한 것"대로 작게 시작한다: 쓰지 않는 import(`UnusedImports`), `*` import(`AvoidStarImport`), 같은 import 두 번(`RedundantImport`).
- [x] `./gradlew checkstyleMain checkstyleTest`를 실행하고 위반 목록을 적는다.
- [x] 빌드와 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 코드 파일은 바뀌지 않는다.
- 빌드는 위반이 있어도 통과한다.
- 확인: `./gradlew checkstyleMain checkstyleTest`, `./gradlew build -x test`, 인수 테스트 전체

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 것 | `build.gradle.kts`: `checkstyle` 플러그인, `checkstyle { toolVersion = "10.12.5"; isIgnoreFailures = true }`. 새 파일 `config/checkstyle/checkstyle.xml`(규칙 3개) |
| 위반 목록 | `./gradlew checkstyleMain checkstyleTest`: `src/main` 51개, `src/test` 14개 파일 모두 위반 0개 |
| 빌드 | `.\gradlew.bat build -x test --rerun-tasks`: `BUILD SUCCESSFUL`, 6초. `check`에 `checkstyleMain`, `checkstyleTest`가 들어갔다 |
| 인수 테스트 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks`: 59개 중 통과 59, 실패 0, 15.4초 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: Checkstyle 설정 추가, 위반은 보고만 함 (구조 변경)` |

- 위반이 0개라서 8-6(규칙마다 고치기)은 지금 규칙으로는 할 일이 없다. 규칙을 더 켤지는 사용자가 정한다.
- Checkstyle은 `src/test`도 검사한다. 포매터와 달리 줄 모양을 바꾸지 않아서 given, when, then 들여쓰기와 부딪치지 않는다.
