# Spotless와 palantir-java-format 설정 추가

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 8-2
- 작성일: 2026-11-22
- 종류: 구조 변경, 스타일 정리 (작동은 바꾸지 않는다)

## 이번에 할 작업

`build.gradle.kts`에 Spotless 플러그인과 palantir-java-format 설정을 넣는다. 포매터를 코드에 적용하지 않고, `check`에도 넣지 않는다(`isEnforceCheck = false`).

## 작업 목록

- [x] `plugins { }`에 `id("com.diffplug.spotless")`를 넣는다.
- [x] `spotless { }`를 넣는다: 대상은 `src/*/java/**/*.java`, 포매터는 `palantirJavaFormat`, `isEnforceCheck = false`.
- [x] `./gradlew spotlessCheck`가 설정을 읽고 위반을 보고하는지 확인한다(이번에는 위반이 있는 것이 정상이다). 어떤 파일이 바뀔지 개수를 적는다.
- [x] `./gradlew build -x test`가 통과하는지 확인한다(`check`에 `spotlessCheck`가 들어가지 않아야 한다).
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 코드 파일은 한 줄도 바뀌지 않는다. `spotlessApply`는 8-3, 8-4에서 한다.
- 검사는 8-17에서 켠다(사용자 결정).
- 확인: `./gradlew spotlessCheck`(위반 보고), `./gradlew build -x test`(통과), 인수 테스트 전체

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 것 | `build.gradle.kts`: 플러그인 `com.diffplug.spotless` 6.25.0, `spotless { isEnforceCheck = false; java { target(...); palantirJavaFormat("2.50.0") } }` |
| `spotlessCheck` | 설정을 읽고 위반을 보고했다(정상). Java 파일 65개(`src/main` 51개, `src/test` 14개) 가운데 60개가 포매터 적용 대상이다 |
| 빌드 | `.\gradlew.bat build -x test --rerun-tasks`: `BUILD SUCCESSFUL`, 3.8초. `check`에 `spotlessCheck`가 들어가지 않았다 |
| 인수 테스트 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks`: 59개 중 통과 59, 실패 0, 14.7초 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: Spotless와 palantir-java-format 설정 추가, 검사는 꺼 둠 (구조 변경)` |

- `spotlessCheck`의 출력은 PowerShell 콘솔에서 한글과 공백이 깨져 보였다. 내용은 `JwtProvider`의 `Jwts.builder()` 줄 들여쓰기가 바뀐다는 것이었다.
