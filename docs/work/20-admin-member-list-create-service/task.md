# 관리자 회원 화면의 목록과 등록이 MemberService를 쓰게 하기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 4-3
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

관리자 회원 화면의 목록(`GET /admin/members`)과 등록(`POST /admin/members`)에서 회원 조회, 이메일 중복 확인, 저장을 `MemberService`로 옮긴다.

## 작업 목록

- [x] `MemberService`에 `getAllMembers()`를 만든다. 템플릿이 `member.email`, `member.point` 같은 엔티티 속성을 읽으므로 `Member` 목록을 그대로 돌려준다.
- [x] `MemberService`에 `createMemberForAdmin(email, password)`를 만든다. 이미 가입한 이메일이면 회원 가입과 같은 `IllegalArgumentException("Email is already registered.")`, 아니면 저장한다.
- [x] `AdminMemberController.list()`는 서비스의 목록을 모델 `members`에 넣는다.
- [x] `AdminMemberController.create()`는 서비스를 부르고, `IllegalArgumentException`을 받으면 지금처럼 `populateNewFormError(model, email, 메시지)`로 같은 화면(`member/new`, 200)을 돌려준다. 성공하면 `/admin/members`로 보낸다.
- [x] 수정, 충전, 삭제와 수정 화면은 아직 옮기지 않으므로 `memberRepository` 주입은 남긴다(4-4).
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 목록 화면: 200, 모델 이름 `members`, 화면 이름 `member/list`(22-1)
- 등록 성공: 302와 이동 주소 `/admin/members`(23-1)
- 이메일 중복: 200, 같은 화면, 오류 문구 `Email is already registered.`, 모델 값 `error`, `email`(23-2). 예외로 500이 나지 않는다.
- 관리자 화면에서는 `NotFoundException`을 쓰지 않는다(0-2).
- 확인할 feature 파일: `admin-member-list.feature` (22-1), `admin-member-create.feature` (23-1, 23-2)

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `MemberService.java` (`getAllMembers`, `createMemberForAdmin` 추가), `AdminMemberController.java` (목록과 등록이 서비스를 부름, 서비스 주입 추가) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 15.3초, 테스트 11.6초 |
| 결과 | 56개 중 통과 56, 실패 0. 22-1, 23-1, 23-2(이메일 중복이면 200과 오류 문구) 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 관리자 회원 화면의 목록과 등록이 MemberService를 쓰게 함 (구조 변경)` |

- 이메일 중복 문구는 이제 서비스가 던진 예외의 메시지에서 온다. 회원 가입과 같은 문장(`Email is already registered.`)이라 화면에 나오는 문구는 그대로다.
