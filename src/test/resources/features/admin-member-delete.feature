Feature: 26. 관리자는 회원을 삭제한다
  지금은 관리자를 확인하는 장치가 없어서 로그인 없이 삭제한다(open-questions 22번).

  # 회원 1은 admin(admin@example.com, 비밀번호 admin1234)이다. 위시와 주문이 없어서 삭제할 수 있다.
  # 삭제됐는지는 로그인으로만 확인한다. 관리자 화면은 확인용으로 쓰지 않는다(test-strategy 5장).
  Scenario: 26-1. 회원을 삭제하면 그 이메일로 로그인할 수 없다
    When 관리자 화면에서 회원 1을 삭제한다
    Then 302가 온다
    And 응답의 이동 주소는 "/admin/members"다
    And 이메일 "admin@example.com", 비밀번호 "admin1234"로 로그인하면 400이 온다
