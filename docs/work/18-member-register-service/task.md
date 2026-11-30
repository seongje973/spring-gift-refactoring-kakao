# 회원 가입을 MemberService로 옮기기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 4-1
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

`MemberService`를 만들고, 회원 가입(`POST /api/members/register`)의 이메일 중복 확인, 저장, 로그인 토큰 발급을 옮긴다.

## 작업 목록

- [x] `MemberService`를 만들고 `register(request)`를 둔다. 순서는 지금과 같다: 이미 가입한 이메일이면 `IllegalArgumentException("Email is already registered.")`, 저장, `jwtProvider.createToken(email)`로 로그인 토큰 발급. `TokenResponse`를 돌려준다.
- [x] `MemberController.register()`는 `@Valid` 검사 뒤 서비스를 부르고 201과 `TokenResponse`를 돌려준다.
- [x] 로그인은 아직 옮기지 않으므로 `memberRepository`, `jwtProvider` 주입은 남긴다(4-2). 서비스의 예외를 400으로 바꾸는 `@ExceptionHandler`도 남긴다.
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 새 이메일: 201과 로그인 토큰. 그 이메일로 로그인할 수 있다(1-1).
- 이미 가입한 이메일: 400 `Email is already registered.`, 기존 비밀번호 그대로(1-2). 영어 메시지는 바꾸지 않는다.
- 비밀번호는 지금처럼 받은 값을 그대로 저장한다(open-questions 7번은 결정 전).
- 확인할 feature 파일: `member.feature` (1-1, 1-2)

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `MemberService.java` (새 파일, `register`), `MemberController.java` (회원 가입이 서비스를 부름, 서비스 주입 추가) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 17초, 테스트 13.3초 |
| 결과 | 56개 중 통과 56, 실패 0. 1-1, 1-2 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 회원 가입을 MemberService로 옮김 (구조 변경)` |

- 옮긴 코드의 `final` 지역 변수는 그대로 두었다. 표기 통일은 C의 8-8에서 한다.
