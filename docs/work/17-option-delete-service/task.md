# 옵션 삭제를 OptionService로 옮기기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 3-3
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

옵션 삭제(`DELETE /api/products/{productId}/options/{optionId}`)의 상품 확인, "옵션 1개" 검사, 옵션 확인, 삭제를 `OptionService`로 옮긴다.

## 작업 목록

- [x] `OptionService`에 `deleteOption(productId, optionId)`를 만든다. 순서는 지금과 같다: 상품 확인(없으면 `NotFoundException`), 옵션이 1개 이하이면 `IllegalArgumentException("옵션이 1개인 상품은 옵션을 삭제할 수 없습니다.")`, 옵션이 없거나 다른 상품의 것이면 `NotFoundException`, 삭제.
- [x] `OptionController.deleteOption()`이 서비스를 부르고 204를 돌려주게 한다.
- [x] 이것으로 옵션 API를 모두 옮기므로, 컨트롤러에서 쓰지 않게 되는 `optionRepository`, `productRepository` 주입과 그 import를 뺀다. 서비스의 예외를 400으로 바꾸는 `@ExceptionHandler`는 남긴다.
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 상품 확인, "옵션 1개" 검사, 옵션 확인 순서(12-4)
- 다른 상품의 옵션은 빈 본문 404(12-3). 옵션 1개 상품은 400과 지금과 같은 메시지(12-2)
- 확인할 feature 파일: `option-delete.feature` (12-1~12-4)

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `OptionService.java` (`deleteOption` 추가), `OptionController.java` (삭제가 서비스를 부름, `optionRepository`, `productRepository` 주입과 import 2개 뺌) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 17.5초, 테스트 13.3초 |
| 결과 | 56개 중 통과 56, 실패 0. 12-1~12-4, 그리고 옵션을 쓰는 6-1, 6-2, 11-1~11-4, 16-1~16-3 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 옵션 삭제를 OptionService로 옮김 (구조 변경)` |

- 컨트롤러 파일을 새로 쓰는 방식으로 고쳤다. `git diff`로 확인한 바뀐 줄은 import 2개, 필드 2개, 생성자, 삭제 메서드 본문뿐이다. 클래스 주석과 `@RequestMapping(path = ...)`, `@DeleteMapping(path = ...)`는 그대로다.
- 이제 `OptionController`는 `OptionService`만 주입받는다.
