# 생성자가 하나인 클래스의 @Autowired 지우기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 8-7
- 작성일: 2026-11-22
- 종류: 구조 변경, 스타일 정리 (작동은 바꾸지 않는다)

## 이번에 할 작업

생성자가 하나뿐인 클래스의 생성자에 붙은 `@Autowired`와 그 import를 지운다. Spring은 생성자가 하나이면 `@Autowired`가 없어도 그 생성자로 주입한다. 다른 클래스는 이미 `@Autowired` 없이 쓰고 있다.

대상: `MemberController`, `AdminMemberController`, `AuthenticationResolver`, `JwtProvider`

## 작업 목록

- [x] 네 클래스에 생성자가 하나뿐인지 확인한다.
- [x] `@Autowired`와 `import org.springframework.beans.factory.annotation.Autowired;`를 지운다.
- [x] 포매터 검사, 빌드, 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 주입은 그대로 된다. 서버가 뜨고 인수 테스트가 통과하면 네 클래스의 주입이 된 것이다(로그인, 회원 가입, 관리자 회원 화면이 모두 이 클래스들을 쓴다).
- `JwtProvider`의 `@Value` 매개변수는 그대로 둔다.
- 확인: `spotlessCheck`, `./gradlew build -x test`, 인수 테스트 전체

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | 네 파일에서 `@Autowired` 한 줄과 import 한 줄씩, 모두 8줄 지움. 네 클래스 모두 생성자가 하나다 |
| 포매터 검사 | 처음에는 `AuthenticationResolver` 등에서 실패했다. Git Bash의 `sed`로 고친 파일의 줄바꿈이 LF로 바뀌었는데, Spotless는 git 설정(`core.autocrlf=true`)대로 CRLF를 기대했기 때문이다. `spotlessApply`로 줄바꿈만 다시 맞추고, `git diff --ignore-cr-at-eol`로 내용은 지운 8줄 말고 바뀌지 않은 것을 확인한 뒤 `spotlessCheck`가 통과했다 |
| 빌드 | `.\gradlew.bat build -x test --rerun-tasks`: `BUILD SUCCESSFUL`, 6.1초. Checkstyle 위반 0개 |
| 인수 테스트 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks`: 59개 중 통과 59, 실패 0, 15.1초. 이 클래스들을 쓰는 1-1, 1-2, 2-1~2-3, 22-1~26-1 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 생성자가 하나인 클래스의 @Autowired 제거 (구조 변경)` |
