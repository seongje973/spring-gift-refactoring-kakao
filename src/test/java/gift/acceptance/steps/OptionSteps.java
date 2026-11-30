package gift.acceptance.steps;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import gift.acceptance.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 옵션 조회, 등록, 삭제. 재고를 다시 조회해 확인하는 단계는 OrderSteps에 있다.
 */
public class OptionSteps {

    private static final String OPTION = "옵션";

    private final ScenarioContext context;

    public OptionSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("^로그인 토큰 없이 상품 (\\d+)의 옵션 목록을 조회한다$")
    public void getOptions(long productId) {
        context.setLastResponse(given().when().get("/api/products/{productId}/options", productId));
    }

    @When("^로그인 토큰 없이 상품 (\\d+)에 옵션명 \"([^\"]*)\", 재고 (\\d+)인 옵션을 등록한다$")
    public void createOption(long productId, String name, int quantity) {
        Response response = given()
            .contentType(ContentType.JSON)
            .body(Map.of("name", name, "quantity", quantity))
        .when()
            .post("/api/products/{productId}/options", productId);

        if (response.statusCode() == 201) {
            context.remember(OPTION, response.jsonPath().getLong("id"));
        }
        context.setLastResponse(response);
    }

    @When("^로그인 토큰 없이 상품 (\\d+)의 옵션 (\\d+)(?:을|를) 삭제한다$")
    public void deleteOption(long productId, long optionId) {
        context.setLastResponse(
            given().when().delete("/api/products/{productId}/options/{optionId}", productId, optionId)
        );
    }

    @Then("^응답의 옵션 번호는 (\\d+(?:, \\d+)*)(?:이다|다)$")
    public void responseOptionIdsAre(String ids) {
        List<Long> actual = context.lastResponse().jsonPath().getList("id", Long.class);
        assertThat(actual).containsExactlyInAnyOrderElementsOf(ScenarioContext.ids(ids));
    }

    @Then("^응답의 옵션 (\\d+) 재고는 (\\d+)(?:이다|다)$")
    public void responseOptionStockIs(long optionId, int expected) {
        Integer stock = context.lastResponse().jsonPath()
            .param("optionId", optionId)
            .get("find { it.id == optionId }.quantity");
        assertThat(stock).as("응답의 옵션 %d 재고", optionId).isEqualTo(expected);
    }

    @Then("^응답의 옵션은 옵션명 \"([^\"]*)\", 재고 (\\d+)(?:이다|다)$")
    public void responseOptionIs(String name, int quantity) {
        Response response = context.lastResponse();
        assertThat(response.jsonPath().getString("name")).isEqualTo(name);
        assertThat(response.jsonPath().getInt("quantity")).isEqualTo(quantity);
    }

    @Then("^상품 (\\d+)의 옵션 번호는 (?:그대로 )?(\\d+(?:, \\d+)*)(?:이다|다)$")
    public void optionIdsAre(long productId, String ids) {
        assertThat(optionIds(productId)).containsExactlyInAnyOrderElementsOf(ScenarioContext.ids(ids));
    }

    @Then("^상품 (\\d+)의 옵션 번호는 (\\d+(?:, \\d+)*)(?:와|과) 방금 등록한 옵션의 번호다$")
    public void optionIdsAreWithCreated(long productId, String ids) {
        List<Long> expected = new ArrayList<>(ScenarioContext.ids(ids));
        expected.add(context.lastRemembered(OPTION));
        assertThat(optionIds(productId)).containsExactlyInAnyOrderElementsOf(expected);
    }

    private List<Long> optionIds(long productId) {
        return given()
        .when()
            .get("/api/products/{productId}/options", productId)
        .then()
            .statusCode(200)
            .extract()
            .jsonPath()
            .getList("id", Long.class);
    }
}
