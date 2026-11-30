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

public class OrderSteps {

    private final ScenarioContext context;

    public OrderSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("^상품 (\\d+)의 옵션 (\\d+) 재고는 (?:그대로 )?(\\d+)(?:이다|다)$")
    public void stockIs(long productId, int optionId, int expected) {
        JsonPath options = given()
        .when()
            .get("/api/products/{productId}/options", productId)
        .then()
            .statusCode(200)
            .extract()
            .jsonPath();

        Integer stock = options.param("optionId", optionId).get("find { it.id == optionId }.quantity");
        assertThat(stock).as("상품 %d의 옵션 %d 재고", productId, optionId).isEqualTo(expected);
    }

    @Given("^(user1|user2)의 주문 내역은 (?:그대로 )?(\\d+)건이다$")
    public void orderCountIs(String member, int expected) {
        int total = given()
            .header("Authorization", context.authorizationOf(member))
        .when()
            .get("/api/orders")
        .then()
            .statusCode(200)
            .extract()
            .path("totalElements");

        assertThat(total).isEqualTo(expected);
    }

    @When("^(user1|user2)(?:이|가) 옵션 (\\d+)(?:을|를) 주문 수량 (\\d+)로 주문한다$")
    public void order(String member, long optionId, int quantity) {
        placeOrder(member, Map.of("optionId", optionId, "quantity", quantity));
    }

    @When("^(user1|user2)(?:이|가) 옵션 (\\d+)(?:을|를) 주문 수량 (\\d+), 주문 메시지 \"([^\"]*)\"로 주문한다$")
    public void orderWithMessage(String member, long optionId, int quantity, String message) {
        placeOrder(member, Map.of("optionId", optionId, "quantity", quantity, "message", message));
    }

    @Then("^응답의 주문은 옵션 (\\d+), 주문 수량 (\\d+), 주문 메시지 \"([^\"]*)\"(?:이다|다)$")
    public void responseOrderIs(long optionId, int quantity, String message) {
        JsonPath body = context.lastResponse().jsonPath();
        assertThat(body.getLong("optionId")).isEqualTo(optionId);
        assertThat(body.getInt("quantity")).isEqualTo(quantity);
        assertThat(body.getString("message")).isEqualTo(message);
    }

    @When("^(user1|user2)(?:이|가) 주문 내역을 조회한다$")
    public void getOrders(String member) {
        context.setLastResponse(
            given()
                .header("Authorization", context.authorizationOf(member))
            .when()
                .get("/api/orders")
        );
    }

    @Then("^응답의 주문 번호는 (\\d+(?:, \\d+)*)(?:이다|다)$")
    public void responseOrderIdsAre(String ids) {
        List<Long> actual = context.lastResponse().jsonPath().getList("content.id", Long.class);
        assertThat(actual).containsExactlyInAnyOrderElementsOf(parseIds(ids));
    }

    @Then("^응답의 주문 (\\d+)(?:은|는) 옵션 (\\d+), 주문 수량 (\\d+), 주문 메시지 \"([^\"]*)\"(?:이다|다)$")
    public void responseOrderInListIs(long orderId, long optionId, int quantity, String message) {
        Map<String, Object> order = context.lastResponse().jsonPath()
            .param("orderId", orderId)
            .get("content.find { it.id == orderId }");

        assertThat(order).as("응답의 주문 %d", orderId).isNotNull();
        assertThat(((Number) order.get("optionId")).longValue()).isEqualTo(optionId);
        assertThat(((Number) order.get("quantity")).intValue()).isEqualTo(quantity);
        assertThat(order.get("message")).isEqualTo(message);
    }

    @Then("^(user1|user2)의 주문 번호는 (\\d+(?:, \\d+)*)(?:와|과) 이번에 성공한 주문의 번호다$")
    public void orderIdsAreWithCreated(String member, String ids) {
        List<Long> created = context.remembered("주문");
        assertThat(created).as("이번 시나리오에서 201로 만들어진 주문").isNotEmpty();

        List<Long> expected = new ArrayList<>(parseIds(ids));
        expected.addAll(created);

        List<Long> actual = given()
            .header("Authorization", context.authorizationOf(member))
        .when()
            .get("/api/orders")
        .then()
            .statusCode(200)
            .extract()
            .jsonPath()
            .getList("content.id", Long.class);

        assertThat(actual).containsExactlyInAnyOrderElementsOf(expected);
    }

    private void placeOrder(String member, Map<String, Object> body) {
        Response response = given()
            .header("Authorization", context.authorizationOf(member))
            .contentType(ContentType.JSON)
            .body(body)
        .when()
            .post("/api/orders");

        if (response.statusCode() == 201) {
            context.remember("주문", response.jsonPath().getLong("id"));
        }
        context.setLastResponse(response);
    }

    private static List<Long> parseIds(String ids) {
        return ScenarioContext.ids(ids);
    }
}
