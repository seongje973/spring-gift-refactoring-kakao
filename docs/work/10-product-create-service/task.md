# 상품 등록을 ProductService로 옮기기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 2-2
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

상품 등록(`POST /api/products`)의 상품명 검사, 카테고리 확인, 저장을 `ProductService`로 옮긴다.

## 작업 목록

- [x] `ProductService`에 `createProduct(request)`를 만든다. 순서는 지금과 같다: 상품명 검사(`ProductNameValidator.validate(name)`, 실패하면 오류 메시지를 ", "로 이은 `IllegalArgumentException`), 카테고리 확인(없으면 `NotFoundException`), 저장.
- [x] `ProductController.createProduct()`는 `@Valid` 검사 뒤 서비스를 부르고, `Location`(`/api/products/{id}`)과 201을 만든다.
- [x] 컨트롤러의 `validateName()`과 `categoryRepository`, `productRepository` 주입은 수정, 삭제가 아직 쓰므로 남긴다. 2-3, 2-4에서 뺀다.
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 상품명 오류는 400과 지금과 같은 메시지 본문. 서비스가 던진 `IllegalArgumentException`도 `ProductController`의 처리기가 400으로 바꾼다.
- 상품명 검사가 카테고리 확인보다 먼저다(7-5).
- 없는 카테고리는 빈 본문 404(7-4).
- API는 "카카오" 상품명을 막는다(`validate(name)`, 19-2). 관리자 화면의 허용(`validate(name, true)`)은 2-6에서 다룬다.
- 확인할 feature 파일: `product.feature` (7-1~7-5), `admin-product-create.feature` (19-2)

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `ProductService.java` (`createProduct`, `validateName`, `CategoryRepository` 주입 추가), `ProductController.java` (등록이 서비스를 부름) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 15초, 테스트 10.8초 |
| 결과 | 50개 중 통과 50, 실패 0. 7-1~7-5, 19-2 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 상품 등록을 ProductService로 옮김 (구조 변경)` |

- 상품명 검사(`validateName`)가 수정이 옮겨질 때까지 컨트롤러와 서비스 두 곳에 있다. 2-3에서 컨트롤러 쪽을 뺀다.
