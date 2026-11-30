package gift.acceptance.steps;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import gift.acceptance.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CategorySteps {

    private static final String CATEGORY = "카테고리";

    private final ScenarioContext context;

    public CategorySteps(ScenarioContext context) {
        this.context = context;
    }

    @When("^로그인 토큰 없이 카테고리 목록을 조회한다$")
    public void getCategories() {
        context.setLastResponse(given().when().get("/api/categories"));
    }

    @When("^로그인 토큰 없이 이름 \"([^\"]*)\", 색 \"([^\"]*)\"인 카테고리를 등록한다$")
    public void createCategory(String name, String color) {
        Response response = given()
            .contentType(ContentType.JSON)
            .body(Map.of("name", name, "color", color, "imageUrl", "https://example.com/c.png"))
        .when()
            .post("/api/categories");

        if (response.statusCode() == 201) {
            context.remember(CATEGORY, response.jsonPath().getLong("id"));
        }
        context.setLastResponse(response);
    }

    /**
     * 수정은 모든 값을 함께 보내야 한다. 지금 값을 읽어 이름만 바꿔 보낸다.
     */
    @When("^로그인 토큰 없이 카테고리 (\\d+)의 이름을 \"([^\"]*)\"(?:으로|로) 수정한다$")
    public void renameCategory(long id, String name) {
        Map<String, Object> current = categories().param("id", id).getMap("find { it.id == id }");
        assertThat(current).as("카테고리 %d", id).isNotNull();

        Map<String, Object> body = new HashMap<>(current);
        body.remove("id");
        body.put("name", name);

        context.setLastResponse(
            given()
                .contentType(ContentType.JSON)
                .body(body)
            .when()
                .put("/api/categories/{id}", id)
        );
    }

    /**
     * 없는 카테고리처럼 지금 값을 읽을 수 없을 때 쓴다. 요청 형식 검사를 지나도록 이미지 URL도 함께 보낸다.
     */
    @When("^로그인 토큰 없이 카테고리 (\\d+)(?:을|를) 이름 \"([^\"]*)\", 색 \"([^\"]*)\"(?:으로|로) 수정한다$")
    public void updateCategory(long id, String name, String color) {
        context.setLastResponse(
            given()
                .contentType(ContentType.JSON)
                .body(Map.of("name", name, "color", color, "imageUrl", "https://example.com/c.png"))
            .when()
                .put("/api/categories/{id}", id)
        );
    }

    @When("^로그인 토큰 없이 방금 등록한 카테고리를 삭제한다$")
    public void deleteCreatedCategory() {
        context.setLastResponse(
            given().when().delete("/api/categories/{id}", context.lastRemembered(CATEGORY))
        );
    }

    @Then("^응답의 카테고리 이름은 \"(.+)\"(?:이다|다)$")
    public void responseCategoryNamesAre(String names) {
        List<String> actual = context.lastResponse().jsonPath().getList("name", String.class);
        assertThat(actual).containsExactlyInAnyOrderElementsOf(parseNames(names));
    }

    @Then("^카테고리 목록의 이름은 \"(.+)\"(?:이다|다)$")
    public void categoryNamesAre(String names) {
        assertThat(categories().getList("name", String.class))
            .containsExactlyInAnyOrderElementsOf(parseNames(names));
    }

    private JsonPath categories() {
        return given()
        .when()
            .get("/api/categories")
        .then()
            .statusCode(200)
            .extract()
            .jsonPath();
    }

    /**
     * 단계 문장의 "전자기기", "패션", "식품"에서 바깥 따옴표는 정규식이 떼고, 나머지를 ", "로 나눈다.
     */
    private static List<String> parseNames(String names) {
        return Arrays.asList(names.split("\", \""));
    }
}
