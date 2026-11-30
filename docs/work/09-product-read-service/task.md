# 상품 목록과 조회를 ProductService로 옮기기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 2-1
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

`ProductService`를 만들고, 상품 목록(`GET /api/products`)과 상품 조회(`GET /api/products/{id}`)의 조회 코드를 옮긴다. 없는 상품은 0-2 결정대로 서비스가 `NotFoundException`을 던지고, 1-3에서 만든 처리기가 빈 본문 404로 바꾼다.

## 작업 목록

- [x] `ProductService`를 만들고 `getProducts(pageable)`을 둔다. 컨트롤러의 `productRepository.findAll(pageable).map(ProductResponse::from)`을 그대로 옮긴다.
- [x] `getProduct(id)`를 둔다. `findById`, 없으면 `NotFoundException`, 있으면 `ProductResponse`를 돌려준다.
- [x] `ProductController`의 목록과 조회가 서비스를 부르게 한다.
- [x] 등록, 수정, 삭제는 아직 옮기지 않으므로 `productRepository`, `categoryRepository` 주입과 컨트롤러의 `@ExceptionHandler(IllegalArgumentException)`는 남긴다.
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 목록: 200과 페이지 응답(`content`, `totalElements` 등). 페이지 요청(`page`, `size`, `sort`)은 지금처럼 컨트롤러가 받아 넘긴다.
- 조회: 있는 상품은 200과 상품 정보, 없는 상품은 빈 본문 404
- `NotFoundException`은 `IllegalArgumentException`이 아니라서 `ProductController`의 400 처리기에 잡히지 않는다.
- `AdminProductController`는 이번에 건드리지 않는다(2-5, 2-6).
- 확인할 feature 파일: `product-view.feature` (4-1, 4-2, 4-3)

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `ProductService.java` (새 파일, `getProducts`, `getProduct`), `ProductController.java` (목록과 조회가 서비스를 부름, 서비스 주입 추가) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 16.0초, 테스트 11.5초 |
| 결과 | 48개 중 통과 48, 실패 0. 4-1(목록), 4-2(조회), 4-3(없는 상품 404) 포함. 상품을 다시 조회해서 404를 보는 9-1, 21-1과 수정 후 다시 조회하는 8-1도 새 조회 경로를 거쳐 통과 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 상품 목록과 조회를 ProductService로 옮김 (구조 변경)` |

- 4-3은 상태 코드만 본다. 상품 조회 404의 빈 본문은 같은 처리기를 쓰는 10-4(카테고리)가 확인한다.
