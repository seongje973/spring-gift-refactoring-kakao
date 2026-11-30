# 주문 내역을 OrderService로 옮기기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 6-2
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

`OrderService`를 만들고, 주문 내역(`GET /api/orders`)의 주문 조회를 옮긴다.

## 작업 목록

- [x] `OrderService`를 만들고 `getOrders(member, pageable)`를 둔다. `orderRepository.findByMemberId(member.getId(), pageable).map(OrderResponse::from)`을 그대로 옮긴다. `@Transactional`은 붙이지 않는다.
- [x] `OrderController.getOrders()`는 지금처럼 로그인 토큰으로 회원을 찾고(없으면 401), 서비스를 부르고 200을 돌려준다.
- [x] 주문하기(6-3)는 카카오 주문 알림이 들어 있어 이번 범위에서 뺐다. 그래서 `orderRepository`, `optionRepository`, `memberRepository`, `kakaoMessageClient` 주입은 남긴다. 쓰지 않는 `wishRepository`도 B의 T-4 결정 전까지 그대로 둔다(S-6).
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 자기 주문만 페이지 응답으로 온다(17-1). 실패한 주문은 남지 않는다(17-2).
- 주문하기(`createOrder`)와 주문 알림(`sendKakaoMessageIfPossible`)은 한 줄도 바꾸지 않는다.
- 확인할 feature 파일: `order-history.feature` (17-1, 17-2)

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `OrderService.java` (새 파일, `getOrders`), `OrderController.java` (주문 내역이 서비스를 부름, 서비스 주입 추가) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 16.2초, 테스트 11.8초 |
| 결과 | 59개 중 통과 59, 실패 0. 17-1, 17-2, 그리고 바꾸지 않은 주문하기의 16-1~16-3 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 주문 내역을 OrderService로 옮김 (구조 변경)` |

- `git diff`로 `createOrder`와 `sendKakaoMessageIfPossible`이 바뀌지 않은 것을 확인했다. 바뀐 줄은 필드 1개, 생성자, `getOrders`의 조회 한 줄뿐이다.
