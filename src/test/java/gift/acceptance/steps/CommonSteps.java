package gift.acceptance.steps;

import static org.assertj.core.api.Assertions.assertThat;

import gift.acceptance.ScenarioContext;
import io.cucumber.java.en.Then;

public class CommonSteps {

    private final ScenarioContext context;

    public CommonSteps(ScenarioContext context) {
        this.context = context;
    }

    // 조사는 숫자를 읽는 소리에 따라 붙는다: 200이, 201이, 400이 / 204가, 302가, 404가
    @Then("^(\\d+)(?:이|가) 온다$")
    public void statusIs(int status) {
        assertThat(context.lastResponse().statusCode()).isEqualTo(status);
    }

    @Then("^응답 본문에 \"([^\"]*)\"(?:이|가) 들어 있다$")
    public void bodyContains(String text) {
        assertThat(context.lastResponse().asString()).contains(text);
    }

    @Then("^응답 본문이 비어 있다$")
    public void bodyIsEmpty() {
        assertThat(context.lastResponse().asString()).isEmpty();
    }

    /**
     * 관리자 화면은 302로 목록 화면에 돌려보낸다. Location은 절대 주소라서 끝부분만 비교한다.
     */
    @Then("^응답의 이동 주소는 \"([^\"]*)\"(?:이다|다)$")
    public void redirectsTo(String path) {
        assertThat(context.lastResponse().header("Location")).endsWith(path);
    }
}
