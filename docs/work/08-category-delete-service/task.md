# 카테고리 삭제를 CategoryService로 옮기기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 1-4
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

카테고리 삭제(`DELETE /api/categories/{id}`)의 `categoryRepository.deleteById(id)`를 `CategoryService`로 옮긴다.

## 작업 목록

- [x] `CategoryService`에 `deleteCategory(id)`를 만든다. 컨트롤러의 `deleteById(id)`를 그대로 옮긴다. 존재 확인은 지금 없으므로 넣지 않는다. `@Transactional`은 붙이지 않는다.
- [x] `CategoryController.deleteCategory()`가 서비스를 부르고 204를 돌려주게 한다.
- [x] 이것으로 카테고리 API 네 개를 모두 옮기므로, 컨트롤러에서 쓰지 않게 되는 `categoryRepository` 주입을 뺀다. 이번 이동 때문에 생기는 미사용이라 이 단위에 넣는다(C의 쪼갠 기준 "아직 옮기지 않은 메서드가 쓰는 Repository 주입은 남긴다, 모두 옮긴 뒤에 뺀다").
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 로그인 토큰 없이 204 No Content. 삭제한 카테고리는 목록에서 사라진다.
- 없는 카테고리를 삭제해도 지금처럼 `deleteById`를 그대로 부른다. 404를 새로 만들지 않는다(만들면 작동 변경).
- 확인할 feature 파일: `category.feature` (10-3)

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `CategoryService.java` (`deleteCategory` 추가), `CategoryController.java` (서비스 호출, `categoryRepository` 주입 뺌) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 17.9초, 테스트 13.3초 |
| 결과 | 48개 중 통과 48, 실패 0 (10-3 삭제 후 목록에서 사라짐 포함) |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 카테고리 삭제를 CategoryService로 옮김 (구조 변경)` |

- 이제 `CategoryController`는 `CategoryService`만 주입받는다. 카테고리 API 네 개 모두 요청 검증과 위임만 한다.
