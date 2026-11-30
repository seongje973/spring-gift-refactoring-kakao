# 포매터를 src/main에 적용하기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 8-3
- 작성일: 2026-11-22
- 종류: 구조 변경, 스타일 정리 (작동은 바꾸지 않는다)

## 이번에 할 작업

`src/main/java`의 Java 파일에 palantir-java-format을 적용한다(`spotlessApply`). 줄 모양(들여쓰기, 줄바꿈, import 순서)만 바뀐다. 카카오 관련 파일도 포함한다(사용자 결정).

## 작업 목록

- [x] `spotlessApply`를 `src/main`에만 적용한다(`-PspotlessFiles`로 범위를 좁힌다). `src/test`는 8-4에서 한다.
- [x] `git diff --stat`으로 `src/main/java` 밖의 파일이 바뀌지 않았는지 확인하고, 바뀐 파일 수와 줄 수를 적는다.
- [x] 바뀐 종류를 확인한다: 공백, 줄바꿈, import 순서만 바뀌었는지 `git diff -w`(공백 무시)로 본다.
- [x] 빌드와 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 코드의 뜻은 바뀌지 않는다. 포매터가 바꾸는 것은 공백, 줄바꿈, import 순서와 빈 줄뿐이다.
- 확인: `./gradlew build -x test`, 인수 테스트 전체

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 것 | `src/main/java`의 Java 파일 51개 중 43개, 207줄 추가, 338줄 삭제. 카카오 관련 파일 5개(`KakaoAuthController`, `KakaoLoginClient`, `KakaoLoginProperties`, `KakaoMessageClient`, `OrderController`)도 포함. 이미 형식에 맞던 8개(`Application`, `AuthenticationResolver`, `common`의 3개, `MemberController`, `OrderRepository`, `OrderService`)는 그대로 |
| 바뀐 종류 | 43개 파일 모두, 공백을 지우고 import 줄을 정렬해서 비교하면 커밋 전과 같다. 바뀐 것은 들여쓰기(이어지는 줄 8칸), 줄바꿈, import 순서와 그 사이 빈 줄뿐이다 |
| 빌드 | `.\gradlew.bat build -x test --rerun-tasks`: `BUILD SUCCESSFUL`, 3.7초 |
| 인수 테스트 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks`: 59개 중 통과 59, 실패 0, 15.2초 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 포매터를 src/main에 적용 (구조 변경)` |

- **범위를 좁히지 못했다.** `-PspotlessFiles`를 주었는데도 `src/test`의 12개 파일까지 포매터가 적용됐다. `src/test`는 8-4에서 바뀔 모양을 먼저 보여 주고 확인받기로 해서, 12개 파일을 마지막 커밋의 내용(`git show HEAD:파일`)으로 다시 썼다. 테스트 파일에는 커밋하지 않은 다른 변경이 없었다. 되돌린 뒤 `src/test`에 바뀐 파일이 없는 것을 확인했다.
