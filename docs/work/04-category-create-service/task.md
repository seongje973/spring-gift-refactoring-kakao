# 카테고리 등록을 CategoryService로 옮기기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 1-2
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

카테고리 등록(`POST /api/categories`)의 저장 코드를 `CategoryService`로 옮긴다.

## 작업 목록

- [x] `CategoryService`에 `createCategory(CategoryRequest)`를 만든다. 컨트롤러의 `categoryRepository.save(request.toEntity())`를 그대로 옮기고, 저장한 카테고리를 `CategoryResponse`로 돌려준다. `@Transactional`은 붙이지 않는다.
- [x] `CategoryController.createCategory()`가 서비스를 부르게 한다. 응답의 `Location`(`/api/categories/{id}`)과 본문은 지금과 같게 만든다.
- [x] 수정, 삭제는 아직 옮기지 않으므로 `categoryRepository` 주입은 남긴다.
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 로그인 토큰 없이 201 Created. `Location` 헤더와 응답 본문의 필드 이름, 값은 그대로다.
- 요청 형식 검사(`@Valid`)는 컨트롤러에 그대로 둔다.
- 확인할 feature 파일: `category.feature` (10-1)

## 결과

| 항목 | 내용 |
|---|---|
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 15.4초, 테스트 10.8초 |
| 결과 | 47개 중 통과 47, 실패 0 (10-1 포함) |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 카테고리 등록을 CategoryService로 옮김 (구조 변경)` |
