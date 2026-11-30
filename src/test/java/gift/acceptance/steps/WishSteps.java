package gift.acceptance.steps;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import gift.acceptance.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class WishSteps {

    private static final String WISH = "위시";

    private final ScenarioContext context;

    public WishSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("^(user1|user2)의 위시 번호는 (?:그대로 )?(\\d+(?:, \\d+)*)(?:이다|다)$")
    public void wishIdsAre(String member, String ids) {
        assertThat(wishIds(member)).containsExactlyInAnyOrderElementsOf(ScenarioContext.ids(ids));
    }

    @Then("^(user1|user2)의 위시 번호는 (\\d+(?:, \\d+)*)(?:와|과) 방금 담은 위시의 번호다$")
    public void wishIdsAreWithCreated(String member, String ids) {
        List<Long> expected = new ArrayList<>(ScenarioContext.ids(ids));
        expected.add(context.lastRemembered(WISH));
        assertThat(wishIds(member)).containsExactlyInAnyOrderElementsOf(expected);
    }

    @When("^(user1|user2)(?:이|가) 자기 로그인 토큰으로 위시 (\\d+)(?:을|를) 삭제한다$")
    public void deleteWish(String member, long wishId) {
        context.setLastResponse(
            given()
                .header("Authorization", context.authorizationOf(member))
            .when()
                .delete("/api/wishes/{id}", wishId)
        );
    }

    @When("^(user1|user2)(?:이|가) 위시 목록을 조회한다$")
    public void getWishes(String member) {
        context.setLastResponse(
            given()
                .header("Authorization", context.authorizationOf(member))
            .when()
                .get("/api/wishes")
        );
    }

    @When("^(user1|user2)(?:이|가) 상품 (\\d+)(?:을|를) 위시에 담는다$")
    public void addWish(String member, long productId) {
        Response response = given()
            .header("Authorization", context.authorizationOf(member))
            .contentType(ContentType.JSON)
            .body(Map.of("productId", productId))
        .when()
            .post("/api/wishes");

        if (response.statusCode() == 201) {
            context.remember(WISH, response.jsonPath().getLong("id"));
        }
        context.setLastResponse(response);
    }

    @Then("^응답의 위시 번호는 (\\d+(?:, \\d+)*)(?:이다|다)$")
    public void responseWishIdsAre(String ids) {
        List<Long> actual = context.lastResponse().jsonPath().getList("content.id", Long.class);
        assertThat(actual).containsExactlyInAnyOrderElementsOf(ScenarioContext.ids(ids));
    }

    @Then("^응답의 위시 (\\d+)(?:은|는) 상품 (\\d+) \"([^\"]*)\"(?:이다|다)$")
    public void responseWishInListIs(long wishId, long productId, String name) {
        Map<String, Object> wish = context.lastResponse().jsonPath()
            .param("wishId", wishId)
            .get("content.find { it.id == wishId }");

        assertThat(wish).as("응답의 위시 %d", wishId).isNotNull();
        assertThat(((Number) wish.get("productId")).longValue()).isEqualTo(productId);
        assertThat(wish.get("name")).isEqualTo(name);
    }

    @Then("^응답의 위시는 상품 (\\d+)(?:이다|다)$")
    public void responseWishProductIs(long productId) {
        assertThat(context.lastResponse().jsonPath().getLong("productId")).isEqualTo(productId);
    }

    @Then("^응답의 위시는 위시 (\\d+), 상품 (\\d+)(?:이다|다)$")
    public void responseWishIs(long wishId, long productId) {
        JsonPath body = context.lastResponse().jsonPath();
        assertThat(body.getLong("id")).isEqualTo(wishId);
        assertThat(body.getLong("productId")).isEqualTo(productId);
    }

    private List<Long> wishIds(String member) {
        return given()
            .header("Authorization", context.authorizationOf(member))
        .when()
            .get("/api/wishes")
        .then()
            .statusCode(200)
            .extract()
            .jsonPath()
            .getList("content.id", Long.class);
    }
}
