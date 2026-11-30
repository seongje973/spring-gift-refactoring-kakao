package gift.acceptance.steps;

import static gift.acceptance.ScenarioContext.amount;
import static io.restassured.RestAssured.given;

import gift.acceptance.ScenarioContext;
import io.cucumber.java.en.When;
import io.restassured.specification.RequestSpecification;

/**
 * 관리자 회원 화면(/admin/members). 폼으로 보내고, 302 이동은 따라가지 않는다.
 * 회원은 회원 번호로 가리킨다. 회원 2는 user1, 회원 3은 user2다.
 */
public class AdminMemberSteps {

    private final ScenarioContext context;

    public AdminMemberSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("^관리자 회원 목록 화면을 연다$")
    public void openMemberList() {
        context.setLastResponse(given().when().get("/admin/members"));
    }

    @When("^관리자 화면에서 이메일 \"([^\"]*)\", 비밀번호 \"([^\"]*)\"(?:으로|로) 회원을 등록한다$")
    public void createMember(String email, String password) {
        context.setLastResponse(
            form()
                .formParam("email", email)
                .formParam("password", password)
                .post("/admin/members")
        );
    }

    @When("^관리자 화면에서 회원 (\\d+)의 이메일을 \"([^\"]*)\", 비밀번호를 \"([^\"]*)\"(?:으로|로) 수정한다$")
    public void updateMember(long id, String email, String password) {
        context.setLastResponse(
            form()
                .formParam("email", email)
                .formParam("password", password)
                .post("/admin/members/{id}/edit", id)
        );
    }

    @When("^관리자 화면에서 회원 (\\d+)의 포인트를 (-?[\\d,]+) 충전한다$")
    public void chargePoint(long id, String amount) {
        context.setLastResponse(
            form()
                .formParam("amount", amount(amount))
                .post("/admin/members/{id}/charge-point", id)
        );
    }

    @When("^관리자 화면에서 회원 (\\d+)(?:을|를) 삭제한다$")
    public void deleteMember(long id) {
        context.setLastResponse(form().post("/admin/members/{id}/delete", id));
    }

    private RequestSpecification form() {
        return given()
            .redirects().follow(false)
            .contentType("application/x-www-form-urlencoded; charset=UTF-8")
        .when();
    }
}
