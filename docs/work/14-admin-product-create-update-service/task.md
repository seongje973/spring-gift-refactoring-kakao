# 관리자 상품 화면의 등록과 수정이 서비스를 쓰게 하기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 2-6
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

관리자 상품 화면의 등록(`GET /admin/products/new`, `POST /admin/products`)과 수정(`GET /admin/products/{id}/edit`, `POST /admin/products/{id}/edit`)에서 상품명 검사, 상품과 카테고리 조회, 저장을 서비스로 옮긴다. 컨트롤러에는 화면 이름을 고르고 모델에 값을 넣는 일만 남긴다.

## 작업 목록

- [x] `ProductService`에 관리자 화면용 메서드를 만든다.
  - `validateNameForAdmin(name)`: `ProductNameValidator.validate(name, true)`의 오류 목록을 돌려준다. "카카오" 허용은 업무 규칙이라 서비스가 정한다. 화면에 오류를 보여 줘야 해서 예외를 던지지 않는다.
  - `getProductForAdmin(id)`: 상품이 없으면 지금과 같은 `NoSuchElementException("상품이 존재하지 않습니다. id=...")`
  - `createProductForAdmin(name, price, imageUrl, categoryId)`: 카테고리가 없으면 지금과 같은 `NoSuchElementException("카테고리가 존재하지 않습니다. id=...")`, 있으면 저장
  - `updateProductForAdmin(product, name, price, imageUrl, categoryId)`: 카테고리 확인, `product.update(...)`, `save(product)`
- [x] `CategoryService`에 화면의 카테고리 선택 목록용 `getAllCategories()`를 만든다. 템플릿이 `category.id`, `category.name`을 읽으므로 지금처럼 `Category` 엔티티 목록을 돌려준다.
- [x] `AdminProductController`의 순서를 지금과 같게 둔다.
  - 등록: 상품명 검사, 오류가 있으면 같은 화면(200), 없으면 서비스로 저장하고 `/admin/products`로 보냄
  - 수정: 상품 조회(없으면 500), 상품명 검사, 오류가 있으면 같은 화면(200), 없으면 서비스로 저장
- [x] 이것으로 관리자 상품 화면을 모두 옮기므로 `productRepository`, `categoryRepository` 주입을 뺀다.
- [x] 인수 테스트를 실행하고, 테스트가 없는 수정 화면 열기는 요청으로 전후를 비교한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 관리자 화면은 "카카오" 상품명을 허용한다(19-1, 20-1). API는 막는다(19-2).
- 상품명 오류는 화면 이름 `product/new`, `product/edit`와 모델 값(`errors`, 입력값, `categories`, 수정은 `product`)을 지금과 같게 넣는다.
- 없는 상품, 없는 카테고리는 지금처럼 `NoSuchElementException`(500). 관리자 화면에서는 `NotFoundException`을 쓰지 않는다(0-2).
- 수정은 상품 조회가 상품명 검사보다 먼저다.
- 확인할 feature 파일: `admin-product-create.feature` (19-1, 19-2), `admin-product-update.feature` (20-1)
- 직접 확인: `GET /admin/products/1/edit`(200), `GET /admin/products/99/edit`(500)를 구조 변경 전에 저장한 응답과 비교한다.

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `ProductService.java` (관리자 화면용 메서드 4개와 `getCategoryForAdmin`), `CategoryService.java` (`getAllCategories`), `AdminProductController.java` (서비스만 주입받고 화면과 모델만 다룸) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 14.8초, 테스트 11초 |
| 결과 | 52개 중 통과 52, 실패 0. 18-1, 19-1, 19-2, 20-1, 21-1 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 관리자 상품 화면의 등록과 수정이 서비스를 쓰게 함 (구조 변경)` |

**직접 확인** (AI가 실행, 사용자 확인 전)

| 요청 | 구조 변경 전 | 구조 변경 후 |
|---|---|---|
| `GET /admin/products/1/edit` | 200, 1892바이트 | 200, 1892바이트, 내용이 한 글자도 다르지 않음 |
| `GET /admin/products/99/edit` | 500, `{"timestamp":"(시각)","status":500,"error":"Internal Server Error","path":"/admin/products/99/edit"}` | 같음 (시각만 다름) |
| `GET /admin/products/new` | 저장하지 않음 | 200, 카테고리 선택지가 있음 |
| `POST /admin/products` (16자 상품명) | 저장하지 않음 | 200, 같은 화면에 "최대 15자" 오류 |
| `POST /admin/products` (상품명 `NewItem`, 카테고리 99) | 저장하지 않음 | 500, 상품 수 6 그대로 |

- 등록 화면과 오류 화면은 구조 변경 전 응답을 저장하지 않았다. 대신 컨트롤러의 모델 값과 화면 이름이 바뀌지 않은 것을 코드로 확인했다. 바뀐 곳은 카테고리 목록을 `categoryRepository.findAll()` 대신 `categoryService.getAllCategories()`로 받는 것뿐이고, 이것도 `findAll()`을 그대로 돌려준다.
- Git Bash의 curl로 한글 상품명을 폼으로 보내면 글자가 깨져 "허용되지 않는 특수 문자" 오류 화면(200)이 나온다. 그래서 카테고리 99 확인은 영문 상품명으로 했다.
