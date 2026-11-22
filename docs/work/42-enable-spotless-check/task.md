# 포매터 검사 켜기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 8-17
- 작성일: 2026-11-22
- 종류: 구조 변경, 스타일 정리 (작동은 바꾸지 않는다)

## 이번에 할 작업

`build.gradle.kts`의 `spotless { }`에서 `isEnforceCheck = false`와 그 주석을 지운다. 그러면 `./gradlew check`와 `./gradlew build`가 `spotlessCheck`를 함께 실행해서, 포매터에 맞지 않는 `src/main` 코드가 들어오면 빌드가 실패한다.

## 지금 상태

- 8-3에서 `src/main/java`에 포매터를 모두 적용했고, 그 뒤 단위(8-7~8-16)마다 `spotlessCheck`가 통과했다.
- 검사 대상은 `src/main/java`뿐이다(8-4, 사용자 결정).

## 작업 목록

- [x] `isEnforceCheck = false`와 위의 주석 한 줄을 지운다.
- [x] `./gradlew build -x test`에서 `spotlessCheck`가 실행되고 통과하는지 확인한다.
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 코드는 바뀌지 않는다.

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 것 | `build.gradle.kts`: `isEnforceCheck = false`와 그 주석 지움 |
| 빌드 | `.\gradlew.bat build -x test --rerun-tasks`: `BUILD SUCCESSFUL`, 6.9초. `spotlessJavaCheck`, `spotlessCheck`, `checkstyleMain`, `checkstyleTest`가 `check` 안에서 실행됨 |
| 일부러 실패시켜 보기 | `Application.java`의 `run(Application.class, args)`에 공백을 넣자 `:spotlessJavaCheck FAILED`(`src\main\java\gift\Application.java`)로 빌드가 실패했다. 되돌린 뒤 내용 차이가 0줄인 것을 확인하고 다시 빌드하자 통과했다 |
| 인수 테스트 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks`: 59개 중 통과 59, 실패 0, 14.6초 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 포매터 검사를 빌드에 넣음 (구조 변경)` |

- 앞으로 `src/main`의 코드를 고친 뒤에는 `./gradlew spotlessApply`로 모양을 맞추고 커밋한다. Windows에서 `sed`, `perl`로 고치면 줄바꿈이 바뀌어 검사가 실패할 수 있는데, 이것도 `spotlessApply`가 맞춘다.
