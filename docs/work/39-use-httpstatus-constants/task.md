# 숫자로 쓴 상태 코드를 HttpStatus 상수로 바꾸기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 8-10
- 작성일: 2026-11-22
- 종류: 구조 변경, 스타일 정리 (작동은 바꾸지 않는다)

## 이번에 할 작업

`ResponseEntity.status(401)`, `status(403)`처럼 숫자로 쓴 상태 코드를 `MemberController`, `KakaoAuthController`처럼 `HttpStatus` 상수(`HttpStatus.UNAUTHORIZED`, `HttpStatus.FORBIDDEN`)로 쓴다.

| 파일 | 곳 |
|---|---|
| `WishController.java` | `status(401)` 3곳 |
| `ServiceExceptionHandler.java` | `status(403)` 1곳 (5-3에서 만든 처리기) |

`OrderController`의 `status(401)` 2곳은 사용자 결정대로 6-3 뒤에 한다.

## 작업 목록

- [x] 네 곳을 `HttpStatus` 상수로 바꾸고 `import org.springframework.http.HttpStatus;`를 넣는다.
- [x] 포매터 검사, 빌드, 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 상태 코드와 빈 본문은 그대로다. 403은 15-1, 15-3이 확인한다.
- 401은 인수 테스트가 없다(test-strategy 2장 "이번에 넣지 않은 것"). `HttpStatus.UNAUTHORIZED`의 값은 401이고, `status(int)`와 `status(HttpStatusCode)`는 같은 응답을 만든다. 서버를 띄워 틀린 로그인 토큰으로 위시 목록을 요청해 401과 빈 본문을 확인한다.

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `WishController.java`의 `status(401)` 3곳, `ServiceExceptionHandler.java`의 `status(403)` 1곳을 상수로 바꾸고, 두 파일에 `HttpStatus` import를 넣음. 내용 차이는 이 6줄뿐 |
| 포매터 검사 | `spotlessCheck` 통과 |
| 빌드 | `.\gradlew.bat build -x test --rerun-tasks`: `BUILD SUCCESSFUL`, 6초. Checkstyle 위반 0개 |
| 인수 테스트 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks`: 59개 중 통과 59, 실패 0, 14.4초. 403은 15-1, 15-3 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 위시와 403 처리기의 상태 코드를 HttpStatus 상수로 씀 (구조 변경)` |

**401 직접 확인** (AI가 실행, 사용자 확인 전)

틀린 로그인 토큰(`Authorization: Bearer invalid-token`)으로 보낸 요청의 응답을 바꾸기 전과 후에 저장해 비교했다. 상태 코드와 헤더가 같다.

| 요청 | 바꾸기 전 | 바꾼 뒤 |
|---|---|---|
| `GET /api/wishes` | 401, `Content-Length: 0` | 같음 |
| `POST /api/wishes` | 401, `Content-Length: 0` | 같음 |
| `DELETE /api/wishes/1` | 401, `Content-Length: 0` | 같음 |
