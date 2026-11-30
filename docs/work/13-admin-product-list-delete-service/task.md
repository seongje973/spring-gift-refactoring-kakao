# 관리자 상품 화면의 목록과 삭제가 ProductService를 쓰게 하기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 2-5
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

관리자 상품 화면의 목록(`GET /admin/products`)과 삭제(`POST /admin/products/{id}/delete`)가 `ProductRepository` 대신 `ProductService`를 부르게 한다.

## 작업 목록

- [x] `ProductService`에 관리자 목록용 `getAllProducts()`를 만든다. `productRepository.findAll()`을 그대로 돌려준다. 템플릿이 `product.category.name` 같은 엔티티 속성을 읽으므로 `ProductResponse`로 바꾸지 않고 `Product` 목록을 그대로 넘긴다.
- [x] `AdminProductController.list()`는 서비스의 목록을 모델 `products`에 넣는다.
- [x] `AdminProductController.delete()`는 2-4에서 만든 `productService.deleteProduct(id)`를 부르고 `/admin/products`로 보낸다.
- [x] 등록, 수정과 그 화면은 아직 옮기지 않으므로 `productRepository`, `categoryRepository` 주입은 남긴다(2-6).
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 목록 화면: 200, 모델 이름 `products`, 화면 이름 `product/list`, 넘기는 값은 지금과 같은 `Product` 목록
- 삭제: 302와 이동 주소 `/admin/products`. 삭제한 상품을 다시 조회하면 404(21-1)
- 관리자 화면에서는 `NotFoundException`을 쓰지 않는다(0-2). 이번 단위에는 404 경로가 없다.
- 확인할 feature 파일: `admin-product-list.feature` (18-1), `admin-product-delete.feature` (21-1)

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `ProductService.java` (`getAllProducts` 추가), `AdminProductController.java` (목록과 삭제가 서비스를 부름, 서비스 주입 추가) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 15초, 테스트 11초 |
| 결과 | 52개 중 통과 52, 실패 0. 18-1(목록 화면에 상품명), 21-1(삭제 후 조회 404) 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 관리자 상품 화면의 목록과 삭제가 ProductService를 쓰게 함 (구조 변경)` |
