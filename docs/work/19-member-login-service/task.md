# 로그인을 MemberService로 옮기기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 4-2
- 작성일: 2026-11-22
- 종류: 구조 변경 (작동은 바꾸지 않는다)

## 이번에 할 작업

로그인(`POST /api/members/login`)의 회원 찾기, 비밀번호 확인, 로그인 토큰 발급을 `MemberService`로 옮긴다.

## 작업 목록

- [x] `MemberService`에 `login(request)`를 만든다. 순서는 지금과 같다: 이메일로 회원 찾기(없으면 `IllegalArgumentException("Invalid email or password.")`), 비밀번호가 없거나 다르면 같은 예외, `jwtProvider.createToken(email)`.
- [x] `MemberController.login()`은 `@Valid` 검사 뒤 서비스를 부르고 200과 `TokenResponse`를 돌려준다.
- [x] 이것으로 회원 API를 모두 옮기므로, 컨트롤러에서 쓰지 않게 되는 `memberRepository`, `jwtProvider` 주입과 그 import를 뺀다. 서비스의 예외를 400으로 바꾸는 `@ExceptionHandler`는 남긴다.
- [x] 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 맞는 이메일과 비밀번호: 200과 로그인 토큰(2-1)
- 틀린 비밀번호와 없는 이메일: 같은 400과 `Invalid email or password.`(2-2, 2-3)
- 카카오 로그인으로 생긴 회원은 비밀번호가 없어서 이메일 로그인이 400이다. 이 확인(`member.getPassword() == null`)도 그대로 옮긴다.
- 확인할 feature 파일: `login.feature` (2-1~2-3)

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `MemberService.java` (`login` 추가), `MemberController.java` (로그인이 서비스를 부름, `memberRepository`, `jwtProvider` 주입과 `JwtProvider` import 뺌) |
| 명령 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` |
| 걸린 시간 | 명령 전체 17초, 테스트 13.3초 |
| 결과 | 56개 중 통과 56, 실패 0. 2-1~2-3, 1-1, 1-2 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 로그인을 MemberService로 옮김 (구조 변경)` |

- 이제 `MemberController`는 `MemberService`만 주입받는다. 생성자의 `@Autowired`는 C의 8-7에서 지운다.
