package gift.acceptance.steps;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import gift.acceptance.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 회원 가입과 로그인 단계. 초기 데이터에 없는 계정도 쓰므로 회원 별칭 대신 이메일과 비밀번호를 그대로 받는다.
 */
public class AuthSteps {

    private final ScenarioContext context;

    public AuthSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("^이메일 \"([^\"]*)\", 비밀번호 \"([^\"]*)\"로 회원 가입한다$")
    public void register(String email, String password) {
        context.setLastResponse(post("/api/members/register", email, password));
    }

    @When("^이메일 \"([^\"]*)\", 비밀번호 \"([^\"]*)\"로 로그인한다$")
    public void login(String email, String password) {
        context.setLastResponse(post("/api/members/login", email, password));
    }

    /**
     * 받은 로그인 토큰이 어느 회원을 가리키는지, 그 회원의 위시 목록으로 확인한다.
     */
    @Then("^응답의 로그인 토큰으로 위시를 조회하면 위시 번호는 (\\d+(?:, \\d+)*)(?:이다|다)$")
    public void wishIdsWithResponseToken(String ids) {
        String token = context.lastResponse().jsonPath().getString("token");
        List<Long> expected = Arrays.stream(ids.split(", "))
            .map(Long::valueOf)
            .toList();

        List<Long> actual = given()
            .header("Authorization", "Bearer " + token)
        .when()
            .get("/api/wishes")
        .then()
            .statusCode(200)
            .extract()
            .jsonPath()
            .getList("content.id", Long.class);

        assertThat(actual).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Then("^응답에 로그인 토큰이 있다$")
    public void responseHasLoginToken() {
        assertThat(context.lastResponse().jsonPath().getString("token")).isNotBlank();
    }

    /**
     * 확인용 로그인이다. 앞 단계의 응답을 검증하는 다른 단계가 이어질 수 있어서 마지막 응답을 바꾸지 않는다.
     */
    @Then("^이메일 \"([^\"]*)\", 비밀번호 \"([^\"]*)\"로 로그인하면 (\\d+)이 온다$")
    public void loginStatusIs(String email, String password, int status) {
        assertThat(post("/api/members/login", email, password).statusCode()).isEqualTo(status);
    }

    private Response post(String path, String email, String password) {
        return given()
            .contentType(ContentType.JSON)
            .body(Map.of("email", email, "password", password))
        .when()
            .post(path);
    }
}
