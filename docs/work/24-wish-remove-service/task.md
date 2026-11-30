# 위시 삭제를 WishService로 옮기기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 5-3
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

위시 삭제(`DELETE /api/wishes/{id}`)의 위시 확인, 소유자 확인, 삭제를 `WishService`로 옮긴다. 남의 위시는 0-2 결정대로 서비스가 `ForbiddenException`을 던지고, 처리기가 빈 본문 403으로 바꾼다.

## 작업 목록

- [x] `gift.common`에 `ForbiddenException`을 만든다. `RuntimeException`을 바로 상속한다.
- [x] `ForbiddenException`을 빈 본문 403으로 바꾸는 처리를 넣는다. 0-2 결정("새 예외만 다루는 `@RestControllerAdvice` 하나")에 맞춰, 1-3의 `NotFoundExceptionHandler`를 두 예외를 함께 다루는 `ServiceExceptionHandler` 하나로 바꾼다. 처음에는 처리기를 따로 하나 더 만들었다가, 결정과 어긋나서 합쳤다.
- [x] `WishService`에 `removeWish(member, id)`를 만든다. 순서는 지금과 같다: 위시 확인(없으면 `NotFoundException`), 소유자가 아니면 `ForbiddenException`, 삭제.
- [x] `WishController.removeWish()`는 지금처럼 로그인 토큰으로 회원을 찾고(없으면 401), 서비스를 부르고 204를 돌려준다.
- [x] 이것으로 위시 API를 모두 옮기므로, 컨트롤러에서 쓰지 않게 되는 `wishRepository` 주입을 뺀다.
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 순서: 401(로그인 토큰), 404(위시 없음), 403(소유자 아님)(15-1, 15-2)
- 없는 위시: 빈 본문 404, 위시 그대로(15-2). 남의 위시: 빈 본문 403, 위시 그대로(15-1, 15-3)
- 확인할 feature 파일: `wish.feature` (15-1~15-3)

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `ForbiddenException.java` (새 파일), `ServiceExceptionHandler.java` (새 파일, `NotFoundException`과 `ForbiddenException`만 다룸), `NotFoundExceptionHandler.java` (지움, 내용은 `ServiceExceptionHandler`로 옮김), `WishService.java` (`removeWish` 추가), `WishController.java` (삭제가 서비스를 부름, `wishRepository` 주입 뺌) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 처리기를 합치기 전 18.7초, 합친 뒤 17.8초(명령 전체) |
| 결과 | 두 번 모두 59개 중 통과 59, 실패 0. 합친 뒤에는 404를 보는 4-3, 6-2, 7-4, 8-2, 8-3, 10-4, 11-3, 12-3, 14-3, 15-2와 403을 보는 15-1, 15-3이 모두 통과 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 위시 삭제를 WishService로 옮김 (구조 변경)` |

- 이제 `WishController`는 `AuthenticationResolver`와 `WishService`만 주입받는다. 로그인 토큰 확인과 401은 컨트롤러에 남았다(S-4).
- 처리기 이름이 바뀐 것은 이 단위에서 처음 403 처리가 생겼기 때문이다. 404 응답(`ResponseEntity.notFound().build()`)은 그대로다.
