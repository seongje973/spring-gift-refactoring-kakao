# 옵션 등록을 OptionService로 옮기기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 3-2
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

옵션 등록(`POST /api/products/{productId}/options`)의 옵션명 검사, 상품 확인, 옵션명 중복 확인, 저장을 `OptionService`로 옮긴다.

## 작업 목록

- [x] `OptionService`에 `createOption(productId, request)`를 만든다. 순서는 지금과 같다: 옵션명 검사(실패하면 오류 메시지를 ", "로 이은 `IllegalArgumentException`), 상품 확인(없으면 `NotFoundException`), 중복 확인(`IllegalArgumentException("이미 존재하는 옵션명입니다.")`), 저장.
- [x] `OptionController.createOption()`은 `@Valid` 검사 뒤 서비스를 부르고, `Location`(`/api/products/{productId}/options/{id}`)과 201을 만든다.
- [x] 이번 이동으로 컨트롤러에서 쓰지 않게 되는 `validateName()`을 뺀다. 삭제가 아직 쓰는 `optionRepository`, `productRepository` 주입과, 서비스의 예외를 400으로 바꾸는 `@ExceptionHandler`는 남긴다.
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 옵션명 검사, 상품 확인, 중복 확인 순서(11-4)
- 없는 상품은 빈 본문 404(11-3). 옵션명 오류와 중복은 400과 지금과 같은 메시지(11-2)
- 확인할 feature 파일: `option-create.feature` (11-1~11-4)

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `OptionService.java` (`createOption`, `validateName` 추가), `OptionController.java` (등록이 서비스를 부름, `validateName()` 뺌) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 15초, 테스트 11.3초 |
| 결과 | 54개 중 통과 54, 실패 0. 11-1~11-4 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 옵션 등록을 OptionService로 옮김 (구조 변경)` |
