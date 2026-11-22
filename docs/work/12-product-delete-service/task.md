# 상품 삭제를 ProductService로 옮기기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 2-4
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

상품 삭제(`DELETE /api/products/{id}`)의 `productRepository.deleteById(id)`를 `ProductService`로 옮긴다.

## 작업 목록

- [x] `ProductService`에 `deleteProduct(id)`를 만든다. `deleteById(id)`를 그대로 옮긴다. 존재 확인은 지금 없으므로 넣지 않는다.
- [x] `ProductController.deleteProduct()`가 서비스를 부르고 204를 돌려주게 한다.
- [x] 이것으로 상품 API를 모두 옮기므로, 컨트롤러에서 쓰지 않게 되는 `productRepository` 주입을 뺀다.
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 204 No Content. 삭제한 상품을 다시 조회하면 404(9-1)
- 없는 상품 삭제에 404를 새로 만들지 않는다(만들면 작동 변경).
- 상품명 오류를 400으로 바꾸는 `ProductController`의 `@ExceptionHandler`는 서비스가 던지는 예외를 받으므로 남긴다.
- 확인할 feature 파일: `product-delete.feature` (9-1)

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `ProductService.java` (`deleteProduct` 추가), `ProductController.java` (삭제가 서비스를 부름, `productRepository` 주입 뺌) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 15초, 테스트 11.1초 |
| 결과 | 52개 중 통과 52, 실패 0. 9-1, 21-1 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 상품 삭제를 ProductService로 옮김 (구조 변경)` |

- 이제 `ProductController`는 `ProductService`만 주입받는다.
