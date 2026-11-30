# 위시 목록을 WishService로 옮기기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 5-1
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

`WishService`를 만들고, 위시 목록(`GET /api/wishes`)의 위시 조회를 옮긴다.

## 작업 목록

- [x] `WishService`를 만들고 `getWishes(member, pageable)`를 둔다. `wishRepository.findByMemberId(member.getId(), pageable).map(WishResponse::from)`을 그대로 옮긴다.
- [x] `WishController.getWishes()`는 지금처럼 로그인 토큰으로 회원을 찾고(없으면 401), 서비스를 부르고 200을 돌려준다.
- [x] 담기, 삭제는 아직 옮기지 않으므로 `wishRepository`, `productRepository` 주입은 남긴다.
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 자기 위시만 페이지 응답으로 온다(13-1).
- 로그인 토큰 확인과 401은 컨트롤러에 둔다(S-4, B의 T-3).
- 지역 변수의 `var`은 그대로 둔다. 표기 통일은 C의 8-8에서 한다.
- 확인할 feature 파일: `wish-list.feature` (13-1)

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `WishService.java` (새 파일, `getWishes`), `WishController.java` (목록이 서비스를 부름, 서비스 주입 추가) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 14.6초, 테스트 11초 |
| 결과 | 56개 중 통과 56, 실패 0. 13-1, 그리고 위시 목록으로 상태를 확인하는 2-1, 14-1, 14-2, 15-1 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 위시 목록을 WishService로 옮김 (구조 변경)` |
