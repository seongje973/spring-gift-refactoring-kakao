Feature: 24. 관리자는 회원의 이메일과 비밀번호를 수정한다
  지금은 관리자를 확인하는 장치가 없어서 로그인 없이 수정한다(open-questions 22번).

  # 회원 2는 user1(user1@example.com, 비밀번호 password1)이다.
  Scenario: 24-1. 회원의 이메일과 비밀번호를 수정하면 새 이메일로 로그인할 수 있다
    When 관리자 화면에서 회원 2의 이메일을 "user1-new@example.com", 비밀번호를 "newpass1"로 수정한다
    Then 302가 온다
    And 응답의 이동 주소는 "/admin/members"다
    And 이메일 "user1-new@example.com", 비밀번호 "newpass1"로 로그인하면 200이 온다
    And 이메일 "user1@example.com", 비밀번호 "password1"로 로그인하면 400이 온다

  # 회원 1은 admin이다. 위시와 주문이 없어서 삭제할 수 있다.
  Scenario: 24-2. 삭제한 회원을 수정하면 404가 아니라 500이 온다 (open-questions 21번)
    Given 관리자 화면에서 회원 1을 삭제한다
    When 관리자 화면에서 회원 1의 이메일을 "admin-new@example.com", 비밀번호를 "admin5678"로 수정한다
    Then 500이 온다
