# 카테고리 수정을 CategoryService로 옮기기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 1-3
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

카테고리 수정(`PUT /api/categories/{id}`)의 조회, 존재 확인, 수정, 저장을 `CategoryService`로 옮긴다. 없는 카테고리는 0-2 결정대로 서비스가 `NotFoundException`을 던지고, 처리기가 빈 본문 404로 바꾼다.

## 작업 목록

- [x] `NotFoundException`을 만든다. `RuntimeException`을 바로 상속한다.
- [x] `NotFoundException`만 다루는 처리기를 만든다. 빈 본문 404를 돌려준다.
- [x] `CategoryService`에 `updateCategory(id, request)`를 만든다. 컨트롤러의 `findById`, 없으면 404, `category.update(...)`, `save(category)`를 그대로 옮기고 `CategoryResponse`를 돌려준다. `@Transactional`은 붙이지 않는다.
- [x] `CategoryController.updateCategory()`가 서비스를 부르고 200과 응답 본문을 돌려주게 한다. `@Valid`는 컨트롤러에 둔다.
- [x] 삭제는 아직 옮기지 않으므로 `categoryRepository` 주입은 남긴다.
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 정한 것

- 처리기를 둘 곳: `gift.common` 패키지에 `NotFoundException`과, 이 예외만 다루는 `@RestControllerAdvice`(`NotFoundExceptionHandler`) 하나를 둔다. (사용자 결정, 2026-11-22)
- 새 클래스의 주석은 기존 코드에 맞춰 영어로 쓴다. 주석 언어를 통일할지는 C의 8(스타일 정리)에서 정한다.

## 지킬 것

- 있는 카테고리: 200과 수정된 카테고리. 응답 본문의 필드 이름과 값은 그대로다.
- 없는 카테고리: 404, 빈 본문, 카테고리 목록 그대로
- 요청 형식이 틀리면(`@Valid`) 지금처럼 404보다 먼저 400이 온다.
- `ForbiddenException`은 이번에 쓰지 않으므로 만들지 않는다(쓰지 않는 클래스만 먼저 넣지 않는다).
- 확인할 feature 파일: `category.feature` (10-2, 10-4)

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `gift/common/NotFoundException.java`, `gift/common/NotFoundExceptionHandler.java` (새 파일), `CategoryService.java`, `CategoryController.java` |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 17.7초, 테스트 13.2초 |
| 결과 | 48개 중 통과 48, 실패 0 (10-2 수정 성공, 10-4 없는 카테고리 404와 빈 본문 포함) |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 카테고리 수정을 CategoryService로 옮김 (구조 변경)` |
