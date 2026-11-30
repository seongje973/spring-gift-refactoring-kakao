# 옵션 목록을 OptionService로 옮기기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 3-1
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

`OptionService`를 만들고, 옵션 목록(`GET /api/products/{productId}/options`)의 상품 확인과 옵션 조회를 옮긴다.

## 작업 목록

- [x] `OptionService`를 만들고 `getOptions(productId)`를 둔다. 상품이 없으면 `NotFoundException`, 있으면 `findByProductId(productId)`를 `OptionResponse` 목록으로 바꿔 돌려준다. 목록은 지금처럼 `Collectors.toList()`로 만든다(`.toList()`로 바꾸는 것은 C의 8-11).
- [x] `OptionController.getOptions()`가 서비스를 부르고 200을 돌려주게 한다.
- [x] 등록, 삭제는 아직 옮기지 않으므로 `optionRepository`, `productRepository` 주입과 `@ExceptionHandler`는 남긴다.
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 있는 상품: 200과 옵션 목록(옵션 번호, 옵션명, 재고). 없는 상품: 빈 본문 404
- 확인할 feature 파일: `option-view.feature` (6-1, 6-2)

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `OptionService.java` (새 파일, `getOptions`), `OptionController.java` (목록이 서비스를 부름, 서비스 주입 추가, `Collectors` import 뺌) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 14.6초, 테스트 10.8초 |
| 결과 | 52개 중 통과 52, 실패 0. 6-1, 6-2 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 옵션 목록을 OptionService로 옮김 (구조 변경)` |
