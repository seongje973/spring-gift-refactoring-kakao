package gift.acceptance.steps;

import static gift.acceptance.ScenarioContext.amount;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import gift.acceptance.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.List;
import java.util.Map;

public class ProductSteps {

    private static final String PRODUCT = "상품";
    private static final String IMAGE_URL = "https://example.com/a.png";

    private final ScenarioContext context;

    public ProductSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("^상품이 (\\d+)개 있다$")
    public void productCountIs(int expected) {
        assertThat(productCount()).isEqualTo(expected);
    }

    @Then("^상품 목록의 상품 수는 (?:그대로 )?(\\d+)개다$")
    public void productListCountIs(int expected) {
        assertThat(productCount()).isEqualTo(expected);
    }

    @When("^로그인 토큰 없이 상품명 \"([^\"]*)\", 가격 ([\\d,]+)원, 카테고리 (\\d+)로 상품을 등록한다$")
    public void createProductWithoutLoginToken(String name, String price, long categoryId) {
        Response response = given()
            .contentType(ContentType.JSON)
            .body(productBody(name, price, categoryId))
        .when()
            .post("/api/products");

        if (response.statusCode() == 201) {
            context.remember(PRODUCT, response.jsonPath().getLong("id"));
        }
        context.setLastResponse(response);
    }

    @When("^로그인 토큰 없이 상품 목록을 조회한다$")
    public void getProducts() {
        context.setLastResponse(given().when().get("/api/products"));
    }

    @When("^로그인 토큰 없이 상품 (\\d+)(?:을|를) 조회한다$")
    public void getProduct(long id) {
        context.setLastResponse(given().when().get("/api/products/{id}", id));
    }

    @When("^로그인 토큰 없이 상품 (\\d+)(?:을|를) 상품명 \"([^\"]*)\", 가격 ([\\d,]+)원, 카테고리 (\\d+)로 수정한다$")
    public void updateProductWithoutLoginToken(long id, String name, String price, long categoryId) {
        context.setLastResponse(
            given()
                .contentType(ContentType.JSON)
                .body(productBody(name, price, categoryId))
            .when()
                .put("/api/products/{id}", id)
        );
    }

    @When("^로그인 토큰 없이 방금 등록한 상품을 삭제한다$")
    public void deleteCreatedProductWithoutLoginToken() {
        context.setLastResponse(
            given().when().delete("/api/products/{id}", context.lastRemembered(PRODUCT))
        );
    }

    @Then("^응답의 상품 번호는 (\\d+(?:, \\d+)*)(?:이다|다)$")
    public void responseProductIdsAre(String ids) {
        List<Long> actual = context.lastResponse().jsonPath().getList("content.id", Long.class);
        assertThat(actual).containsExactlyInAnyOrderElementsOf(ScenarioContext.ids(ids));
    }

    @Then("^응답의 상품명은 \"([^\"]*)\"이고 가격은 ([\\d,]+)원이다$")
    public void responseProductIs(String name, String price) {
        Response response = context.lastResponse();
        assertThat(response.jsonPath().getString("name")).isEqualTo(name);
        assertThat(response.jsonPath().getInt("price")).isEqualTo(amount(price));
    }

    @Then("^응답의 상품 번호로 조회하면 상품명 \"([^\"]*)\", 가격 ([\\d,]+)원이 온다$")
    public void createdProductCanBeFetched(String name, String price) {
        long id = context.lastResponse().jsonPath().getLong("id");
        assertProductIs(id, name, price);
    }

    @Then("^방금 등록한 상품을 조회하면 상품명 \"([^\"]*)\", 가격 ([\\d,]+)원이 온다$")
    public void rememberedProductIs(String name, String price) {
        assertProductIs(context.lastRemembered(PRODUCT), name, price);
    }

    @Then("^방금 등록한 상품을 조회하면 (\\d+)(?:이|가) 온다$")
    public void rememberedProductStatusIs(int status) {
        Response response = given().when().get("/api/products/{id}", context.lastRemembered(PRODUCT));
        assertThat(response.statusCode()).isEqualTo(status);
    }

    // --- 관리자 화면(/admin/products). 폼으로 보내고, 302 이동은 따라가지 않는다. ---

    /**
     * 관리자 화면은 302만 돌려주고 상품 번호를 알려 주지 않는다.
     * 그래서 등록한 뒤 상품 목록에서 같은 상품명을 찾아 그 번호를 기억한다.
     */
    @When("^관리자 화면에서 상품명 \"([^\"]*)\", 가격 ([\\d,]+)원, 카테고리 (\\d+)로 상품을 등록한다$")
    public void createProductOnAdminScreen(String name, String price, long categoryId) {
        Response response = adminForm(name, price, categoryId).post("/admin/products");
        context.setLastResponse(response);

        if (response.statusCode() == 302) {
            List<Long> found = given()
                .queryParam("size", 100)
            .when()
                .get("/api/products")
            .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .param("name", name)
                .getList("content.findAll { it.name == name }.id", Long.class);
            assertThat(found).as("상품명 \"%s\"인 상품", name).hasSize(1);
            context.remember(PRODUCT, found.get(0));
        }
    }

    @When("^관리자 화면에서 방금 등록한 상품을 상품명 \"([^\"]*)\", 가격 ([\\d,]+)원, 카테고리 (\\d+)로 수정한다$")
    public void updateRememberedProductOnAdminScreen(String name, String price, long categoryId) {
        context.setLastResponse(
            adminForm(name, price, categoryId)
                .post("/admin/products/{id}/edit", context.lastRemembered(PRODUCT))
        );
    }

    @When("^관리자 화면에서 방금 등록한 상품을 삭제한다$")
    public void deleteRememberedProductOnAdminScreen() {
        context.setLastResponse(
            given()
                .redirects().follow(false)
            .when()
                .post("/admin/products/{id}/delete", context.lastRemembered(PRODUCT))
        );
    }

    @When("^관리자 상품 목록 화면을 연다$")
    public void openAdminProductList() {
        context.setLastResponse(given().when().get("/admin/products"));
    }

    @Then("^관리자 상품 목록 화면에 \"([^\"]*)\"(?:이|가) 들어 있다$")
    public void adminProductListContains(String text) {
        String html = given().when().get("/admin/products").then().statusCode(200).extract().asString();
        assertThat(html).contains(text);
    }

    private RequestSpecification adminForm(String name, String price, long categoryId) {
        return given()
            .redirects().follow(false)
            .contentType("application/x-www-form-urlencoded; charset=UTF-8")
            .formParam("name", name)
            .formParam("price", amount(price))
            .formParam("imageUrl", IMAGE_URL)
            .formParam("categoryId", categoryId)
        .when();
    }

    private Map<String, Object> productBody(String name, String price, long categoryId) {
        return Map.of(
            "name", name,
            "price", amount(price),
            "imageUrl", IMAGE_URL,
            "categoryId", categoryId
        );
    }

    private void assertProductIs(long id, String name, String price) {
        Response response = given().when().get("/api/products/{id}", id);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getString("name")).isEqualTo(name);
        assertThat(response.jsonPath().getInt("price")).isEqualTo(amount(price));
    }

    private int productCount() {
        return given()
        .when()
            .get("/api/products")
        .then()
            .statusCode(200)
            .extract()
            .path("totalElements");
    }
}
