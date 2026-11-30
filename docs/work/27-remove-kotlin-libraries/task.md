# Kotlin 라이브러리 지우기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 9-3-2
- 작성일: 2026-11-22
- 종류: 구조 변경, 불필요 코드 제거 (작동은 바꾸지 않는다)

## 이번에 할 작업

`build.gradle.kts`에서 쓰지 않는 Kotlin 라이브러리 3개(`jackson-module-kotlin`, `kotlin-reflect`, `kotlin-test-junit5`)를 지운다.

## 지우기 전에 확인한 근거

| 확인할 것 | 결과 |
|---|---|
| 주변 주석이나 TODO에 의도가 있는가 | 없음 |
| `git blame`으로 누가 왜 추가했는가 | `55ca9e4` (2026-02-18, "feat: set up the project"). 이유는 적혀 있지 않다 |
| 4단계(작동 변경)와 충돌하지 않는가 | 충돌하지 않는다 |
| 쓰는 곳이 있는가 | 없음. `src`에서 `kotlin`으로 시작하는 import와 `KotlinModule`을 쓰는 곳이 없다 |
| 지우기로 한 근거 | 사용자 결정 (2026-11-22, 9-1 결과) |

## 작업 목록

- [x] `dependencies { }`에서 세 줄을 지운다.
- [x] 빌드(`./gradlew build -x test`)와 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 응답 JSON이 지금과 같다. `jackson-module-kotlin`은 Spring Boot가 Kotlin 클래스를 위해 Jackson에 등록하는 모듈이라, Java 클래스와 record의 JSON에는 영향이 없어야 한다. 인수 테스트가 응답 본문의 필드 이름과 값을 본다.
- 확인: `./gradlew build -x test`, 인수 테스트 전체

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `build.gradle.kts`: Kotlin 라이브러리 3줄 지움 |
| 빌드 | `.\gradlew.bat build -x test --rerun-tasks`: `BUILD SUCCESSFUL`, 5.1초 |
| 인수 테스트 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks`: 59개 중 통과 59, 실패 0, 17.7초. 응답 본문의 필드 이름과 값을 보는 시나리오가 모두 통과해서 JSON은 그대로다 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 쓰지 않는 Kotlin 라이브러리 제거 (구조 변경)` |
