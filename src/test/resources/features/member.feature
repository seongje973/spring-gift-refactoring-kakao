Feature: 1. 비회원은 이메일과 비밀번호로 회원 가입을 한다
  회원 가입하면 바로 로그인 토큰을 받는다.

  # new@example.com은 초기 데이터에 없는 이메일이다.
  # 가입했는지는 같은 이메일과 비밀번호로 로그인해서 확인한다.
  Scenario: 1-1. 새 이메일로 회원 가입하면 로그인 토큰을 받고, 그 이메일로 로그인할 수 있다
    When 이메일 "new@example.com", 비밀번호 "newpass1"로 회원 가입한다
    Then 201이 온다
    And 응답에 로그인 토큰이 있다
    And 이메일 "new@example.com", 비밀번호 "newpass1"로 로그인하면 200이 온다

  # user1@example.com은 초기 데이터의 user1(회원 2번)이고 비밀번호는 password1이다.
  # 가입이 거부된 뒤에도 기존 비밀번호가 그대로인지, 새 비밀번호로 덮어쓰지 않았는지 로그인으로 확인한다.
  Scenario: 1-2. 이미 가입한 이메일로는 회원 가입할 수 없다
    When 이메일 "user1@example.com", 비밀번호 "other1234"로 회원 가입한다
    Then 400이 온다
    And 응답 본문에 "Email is already registered."가 들어 있다
    And 이메일 "user1@example.com", 비밀번호 "password1"로 로그인하면 200이 온다
    And 이메일 "user1@example.com", 비밀번호 "other1234"로 로그인하면 400이 온다
