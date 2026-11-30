# 위시 담기를 WishService로 옮기기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 5-2
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

위시 담기(`POST /api/wishes`)의 상품 확인, 이미 담은 위시 확인, 저장을 `WishService`로 옮긴다.

## 작업 목록

- [x] `WishService`에 `addWish(member, request)`를 만든다. 순서는 지금과 같다: 상품 확인(없으면 `NotFoundException`), 같은 회원과 상품의 위시가 있으면 그 위시, 없으면 새로 저장.
- [x] 결과는 위시와 "새로 만들었는지"를 함께 담은 `WishAddResult`(record)로 돌려준다. 201과 200 중 무엇을 줄지는 HTTP 응답의 일이라 컨트롤러가 정한다.
- [x] `WishController.addWish()`는 지금처럼 로그인 토큰으로 회원을 찾고(없으면 401), 서비스를 부른 뒤 새로 만들었으면 201과 `Location`(`/api/wishes/{id}`), 이미 있었으면 200을 돌려준다.
- [x] 이번 이동으로 컨트롤러에서 쓰지 않게 되는 `productRepository` 주입과 import를 뺀다. 삭제가 아직 쓰는 `wishRepository`는 남긴다.
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 새 위시: 201, `Location`, 위시(14-1). 이미 담은 상품: 200과 기존 위시(14-2). 없는 상품: 빈 본문 404, 위시 그대로(14-3)
- 순서: 401(로그인 토큰), 404(상품 없음), 이미 담은 위시 확인
- 확인할 feature 파일: `wish-add.feature` (14-1~14-3)

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `WishAddResult.java` (새 파일), `WishService.java` (`addWish`, `ProductRepository` 주입 추가), `WishController.java` (담기가 서비스를 부름, `productRepository` 주입과 import 뺌) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 14.9초, 테스트 11.2초 |
| 결과 | 57개 중 통과 57, 실패 0. 14-1(201), 14-2(200), 14-3(404) 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 위시 담기를 WishService로 옮김 (구조 변경)` |

- 옮긴 코드의 `// check product`, `// check duplicate` 주석과 `var`은 그대로 두었다. 정리는 C의 8-8, 9-5에서 한다.
