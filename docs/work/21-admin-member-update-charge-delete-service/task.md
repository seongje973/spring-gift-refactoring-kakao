# 관리자 회원 화면의 수정, 포인트 충전, 삭제가 MemberService를 쓰게 하기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 4-4
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

관리자 회원 화면의 수정 화면 열기(`GET /admin/members/{id}/edit`), 수정(`POST /admin/members/{id}/edit`), 포인트 충전(`POST /admin/members/{id}/charge-point`), 삭제(`POST /admin/members/{id}/delete`)에서 회원 조회, 수정, 충전, 저장, 삭제를 `MemberService`로 옮긴다.

## 작업 목록

- [x] `MemberService`에 관리자 화면용 메서드를 만든다.
  - `getMemberForAdmin(id)`: 회원이 없으면 지금과 같은 `IllegalArgumentException("Member not found. id=...")`
  - `updateMemberForAdmin(id, email, password)`: 회원 조회, `member.update(...)`, `save(member)`
  - `chargePointForAdmin(id, amount)`: 회원 조회, `member.chargePoint(amount)`, `save(member)`
  - `deleteMemberForAdmin(id)`: `deleteById(id)`
- [x] `AdminMemberController`의 네 메서드가 서비스를 부르게 한다. 화면 이름과 이동 주소는 그대로 둔다.
- [x] 이것으로 관리자 회원 화면을 모두 옮기므로 `memberRepository` 주입을 뺀다.
- [x] 인수 테스트를 실행하고, 테스트가 없는 수정 화면 열기는 요청으로 전후를 비교한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 없는 회원 수정은 500(24-2). 0 이하 충전은 500이고 포인트 그대로(25-2, 25-3). 이 컨트롤러에는 `@ExceptionHandler`가 없어서 `IllegalArgumentException`이 500이 된다. 처리기를 새로 넣지 않는다(B의 T-2).
- 수정, 충전, 삭제 성공은 302와 이동 주소 `/admin/members`
- 관리자 화면에서는 `NotFoundException`을 쓰지 않는다(0-2).
- 확인할 feature 파일: `admin-member-update.feature` (24-1, 24-2), `admin-member-point.feature` (25-1~25-3), `admin-member-delete.feature` (26-1)
- 직접 확인: `GET /admin/members/2/edit`(200), `GET /admin/members/99/edit`(500)를 구조 변경 전에 저장한 응답과 비교한다.

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `MemberService.java` (관리자 화면용 메서드 4개), `AdminMemberController.java` (네 메서드가 서비스를 부름, `memberRepository` 주입 뺌) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 17.8초, 테스트 13.6초 |
| 결과 | 56개 중 통과 56, 실패 0. 24-1, 24-2, 25-1~25-3, 26-1 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 관리자 회원 화면의 수정, 포인트 충전, 삭제가 MemberService를 쓰게 함 (구조 변경)` |

**직접 확인** (AI가 실행, 사용자 확인 전)

| 요청 | 구조 변경 전 | 구조 변경 후 |
|---|---|---|
| `GET /admin/members/2/edit` | 200, 1251바이트 | 200, 1251바이트, 내용이 한 글자도 다르지 않음 |
| `GET /admin/members/99/edit` | 500, `{"timestamp":"(시각)","status":500,"error":"Internal Server Error","path":"/admin/members/99/edit"}` | 같음 (시각만 다름) |
| `POST /admin/members/99/charge-point` (amount=100) | 확인하지 않음(open-questions 21번이 "같은 방식이라 500일 것"이라고 적음) | 500 |

- 이제 `AdminMemberController`는 `MemberService`만 주입받는다. 생성자의 `@Autowired`는 C의 8-7에서 지운다.
