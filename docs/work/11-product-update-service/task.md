# 상품 수정을 ProductService로 옮기기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 2-3
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

상품 수정(`PUT /api/products/{id}`)의 상품명 검사, 카테고리 확인, 상품 확인, 수정, 저장을 `ProductService`로 옮긴다.

## 작업 목록

- [x] `ProductService`에 `updateProduct(id, request)`를 만든다. 순서는 지금과 같다: 상품명 검사, 카테고리 확인(없으면 `NotFoundException`), 상품 확인(없으면 `NotFoundException`), `product.update(...)`, `save(product)`.
- [x] `ProductController.updateProduct()`는 `@Valid` 검사 뒤 서비스를 부르고 200을 돌려준다.
- [x] 이번 이동으로 컨트롤러에서 쓰지 않게 되는 `validateName()`, `categoryRepository` 주입, 그 import를 뺀다. `productRepository`는 삭제가 아직 쓰므로 남긴다.
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 상품명 검사, 카테고리 확인, 상품 확인 순서(8-4)
- 없는 카테고리(8-3), 없는 상품(8-2)은 빈 본문 404
- 수정 성공은 200과 수정된 상품(8-1)
- 확인할 feature 파일: `product-update.feature` (8-1~8-4)

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `ProductService.java` (`updateProduct` 추가), `ProductController.java` (수정이 서비스를 부름, `validateName()`, `categoryRepository` 주입, import 3개 뺌) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 15.1초, 테스트 11.3초 |
| 결과 | 52개 중 통과 52, 실패 0. 8-1~8-4, 7-1~7-5, 20-1 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 상품 수정을 ProductService로 옮김 (구조 변경)` |

- 이제 상품명 검사는 `ProductService` 한 곳에만 있다.
