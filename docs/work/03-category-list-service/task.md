# 카테고리 목록 조회를 CategoryService로 옮기기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 1-1
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 작업 목록

- [x] `src/main/java/gift/category/CategoryService.java`를 만든다. `@Transactional`은 붙이지 않는다.
- [x] 컨트롤러의 목록 코드(`findAll()`, `CategoryResponse::from`, `toList()`)를 `CategoryService.getCategories()`로 그대로 옮긴다.
- [x] `CategoryController.getCategories()`가 `categoryService.getCategories()`를 부르게 한다. 등록, 수정, 삭제는 아직 옮기지 않으므로 `categoryRepository` 주입은 남긴다.
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 응답: 200과 카테고리 목록. 필드 이름과 값은 그대로다.
- 확인할 feature 파일: `category-view.feature` (5-1)

## 결과

| 항목 | 내용 |
|---|---|
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 15.6초, 테스트 11.1초 |
| 결과 | 47개 중 통과 47, 실패 0 (5-1 포함) |
| 출처 | AI가 실행 |
| 커밋 | `af15f96` `refactor: 카테고리 목록 조회를 CategoryService로 옮김 (구조 변경)` |
