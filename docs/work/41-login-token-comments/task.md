# 로그인 토큰 주석을 용어 사전에 맞추기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 8-16
- 작성일: 2026-11-22
- 종류: 구조 변경, 스타일 정리 (작동은 바꾸지 않는다)

## 이번에 할 작업

주석에서 로그인 토큰을 "JWT token", "JWT access token"으로 부르는 곳을 용어 사전의 이름(login token)으로 맞춘다. "access token"은 용어 사전에서 카카오 액세스 토큰을 뜻해서, 로그인 토큰에 쓰면 헷갈린다(`AGENTS.md`의 "코드가 오해를 부르는 곳").

| 파일 | 지금 | 바꿀 안 |
|---|---|---|
| `TokenResponse.java` | Response containing a JWT access token. | Response containing a login token (a signed JWT issued by this service). |
| `JwtProvider.java` (클래스) | Provides JWT token creation and validation. | Creates and validates login tokens (signed JWTs). |
| `JwtProvider.getEmail` | Extracts the email (subject) from a signed JWT token. / @param token the JWT token string | Extracts the email (subject) from a login token. / @param token the login token |
| `JwtProvider.createToken` | Creates a new signed JWT token for the given email. / @return the compact JWT token string | Creates a login token for the given email. / @return the login token as a compact JWT string |

`KakaoAuthController`의 "issues a service JWT"는 사용자 결정대로 7-1 뒤에 한다. 코드의 이름(`JwtProvider`, `TokenResponse.token`)은 바꾸지 않는다(`token`은 JSON 필드라 B의 T-6).

## 작업 목록

- [x] 위 표대로 주석만 바꾼다. `@author`, `@since`는 그대로 둔다(8-12).
- [x] 포매터 검사, 빌드, 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `TokenResponse.java` 주석 1줄, `JwtProvider.java` 주석 5줄. 코드 줄은 바뀌지 않음 |
| 포매터 검사 | `spotlessCheck` 통과 |
| 빌드 | `.\gradlew.bat build -x test --rerun-tasks`: `BUILD SUCCESSFUL`, 6.1초. Checkstyle 위반 0개 |
| 인수 테스트 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks`: 59개 중 통과 59, 실패 0, 14.4초 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 로그인 토큰 주석을 용어 사전 이름으로 맞춤 (구조 변경)` |
