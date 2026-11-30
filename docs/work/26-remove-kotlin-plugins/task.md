# Kotlin 플러그인 지우기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 9-3-1
- 작성일: 2026-11-22
- 종류: 구조 변경, 불필요 코드 제거 (작동은 바꾸지 않는다)

## 이번에 할 작업

`build.gradle.kts`에서 쓰지 않는 Kotlin 플러그인 3개(`kotlin("jvm")`, `kotlin("plugin.spring")`, `kotlin("plugin.jpa")`)와 그 설정(`kotlin { }`, `allOpen { }`)을 지운다.

## 지우기 전에 확인한 근거

| 확인할 것 | 결과 |
|---|---|
| 주변 주석이나 TODO에 의도가 있는가 | 없음. `build.gradle.kts`에 주석이 없고, 프로젝트에 TODO가 없다 |
| `git blame`으로 누가 왜 추가했는가 | `55ca9e4` (2026-02-18, "feat: set up the project"). 프로젝트를 처음 만든 커밋이라 이유는 적혀 있지 않다 |
| 4단계(작동 변경)와 충돌하지 않는가 | 충돌하지 않는다. B의 T-1~T-7 가운데 Kotlin을 쓰는 것은 없다 |
| 쓰는 곳이 있는가 | 없음. `src` 아래에 `*.kt` 파일이 없다 |
| 지우기로 한 근거 | 사용자 결정 (2026-11-22, 9-1 결과) |

## 작업 목록

- [x] `plugins { }`에서 Kotlin 플러그인 3개를 지우고, `java` 플러그인을 넣는다. 지금은 `kotlin("jvm")`이 `java` 플러그인을 대신 켜 주고 있어서, 빼기만 하면 Java 소스가 컴파일되지 않는다.
- [x] `kotlin { compilerOptions { ... } }`와 `allOpen { ... }`을 지운다. 둘 다 Kotlin 플러그인이 있어야 쓸 수 있는 설정이고, Kotlin 클래스에만 쓰인다.
- [x] ktlint 플러그인과 `ktlint { }`는 남긴다(9-2, 8-2 뒤로 미룸).
- [x] Kotlin 라이브러리는 남긴다(9-3-2에서 따로 지운다).
- [x] 빌드(`./gradlew build -x test`)와 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- Java 컴파일, 실행, 인수 테스트가 지금과 같다.
- 엔티티는 Java 클래스라서 `allOpen`이 없어도 `final`이 아니다. 엔티티마다 `protected` 기본 생성자가 이미 있어서 `plugin.jpa`(no-arg)도 필요 없다.
- 확인: `./gradlew build -x test`, 인수 테스트 전체

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `build.gradle.kts`: Kotlin 플러그인 3줄과 `kotlin { }`, `allOpen { }`을 지우고 `java` 한 줄을 넣음 |
| 빌드 | `.\gradlew.bat build -x test --rerun-tasks`: `BUILD SUCCESSFUL`, 11초. `compileJava`, `bootJar`, ktlint의 Gradle 스크립트 검사(`ktlintKotlinScriptCheck`)가 모두 통과 |
| 인수 테스트 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks`: 59개 중 통과 59, 실패 0, 15.3초 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 쓰지 않는 Kotlin 플러그인과 설정 제거 (구조 변경)` |

- 인수 테스트를 돌릴 때 실행된 작업이 6개에서 5개로 줄었다. Kotlin 컴파일 확인 작업이 빠졌기 때문이다.
