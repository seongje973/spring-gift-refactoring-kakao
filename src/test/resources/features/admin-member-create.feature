Feature: 23. 관리자는 회원을 등록한다

  # member4@example.com은 초기 데이터에 없는 이메일이다. 등록됐는지는 그 이메일로 로그인해서 확인한다.
  Scenario: 23-1. 관리자 화면에서 회원을 등록하면 그 이메일로 로그인할 수 있다
    When 관리자 화면에서 이메일 "member4@example.com", 비밀번호 "pass4444"로 회원을 등록한다
    Then 302가 온다
    And 응답의 이동 주소는 "/admin/members"다
    And 이메일 "member4@example.com", 비밀번호 "pass4444"로 로그인하면 200이 온다

  # 이미 가입한 이메일이면 목록으로 돌려보내지 않고, 등록 화면을 200으로 다시 보여 주며 오류를 띄운다.
  # 기존 비밀번호가 그대로인지 로그인으로 확인한다.
  Scenario: 23-2. 이미 가입한 이메일로는 회원을 등록할 수 없다 (open-questions 24번)
    When 관리자 화면에서 이메일 "user1@example.com", 비밀번호 "other1234"로 회원을 등록한다
    Then 200이 온다
    And 응답 본문에 "Email is already registered."가 들어 있다
    And 이메일 "user1@example.com", 비밀번호 "password1"로 로그인하면 200이 온다
    And 이메일 "user1@example.com", 비밀번호 "other1234"로 로그인하면 400이 온다
