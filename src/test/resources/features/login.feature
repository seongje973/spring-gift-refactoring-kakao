Feature: 2. 비회원은 이메일과 비밀번호로 로그인한다
  로그인하면 로그인 토큰을 받는다.
  비밀번호는 평문 그대로 비교한다(open-questions 7번). HTTP 응답으로는 드러나지 않아서 시나리오로 확인하지 않는다.

  # user1@example.com은 초기 데이터의 user1(회원 2번)이고 비밀번호는 password1이다.
  # user1의 위시는 위시 1(맥북)과 위시 2(나이키)다. 받은 로그인 토큰이 user1을 가리키는지 위시 목록으로 확인한다.
  Scenario: 2-1. 맞는 이메일과 비밀번호로 로그인하면 로그인 토큰을 받는다
    When 이메일 "user1@example.com", 비밀번호 "password1"로 로그인한다
    Then 200이 온다
    And 응답에 로그인 토큰이 있다
    And 응답의 로그인 토큰으로 위시를 조회하면 위시 번호는 1, 2다

  Scenario: 2-2. 비밀번호가 틀리면 로그인할 수 없다
    When 이메일 "user1@example.com", 비밀번호 "wrong1234"로 로그인한다
    Then 400이 온다
    And 응답 본문에 "Invalid email or password."가 들어 있다

  # 2-2와 같은 메시지가 온다. 메시지만으로는 그 이메일이 가입돼 있는지 알 수 없다.
  Scenario: 2-3. 가입하지 않은 이메일로는 로그인할 수 없다
    When 이메일 "nobody@example.com", 비밀번호 "password1"로 로그인한다
    Then 400이 온다
    And 응답 본문에 "Invalid email or password."가 들어 있다
