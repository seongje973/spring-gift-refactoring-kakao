package gift.acceptance;

import io.cucumber.spring.ScenarioScope;
import io.restassured.response.Response;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * 한 시나리오 안에서 단계 정의 클래스들이 함께 쓰는 값. 시나리오마다 새로 만들어진다.
 */
@Component
@ScenarioScope
public class ScenarioContext {

    private Response lastResponse;
    private final Map<String, String> loginTokens = new HashMap<>();
    private final Map<String, List<Long>> createdIds = new HashMap<>();

    public void setLastResponse(Response response) {
        this.lastResponse = response;
    }

    public Response lastResponse() {
        if (lastResponse == null) {
            throw new IllegalStateException("아직 보낸 요청이 없다.");
        }
        return lastResponse;
    }

    public String authorizationOf(String alias) {
        return "Bearer " + loginTokens.computeIfAbsent(alias, Members::login);
    }

    /**
     * 이 시나리오에서 새로 만든 것(주문, 상품, 위시 등)의 번호를 종류별로 기억한다.
     * 번호를 미리 정하지 않고 응답에서 받는다.
     */
    public void remember(String kind, long id) {
        createdIds.computeIfAbsent(kind, k -> new ArrayList<>()).add(id);
    }

    public List<Long> remembered(String kind) {
        return List.copyOf(createdIds.getOrDefault(kind, List.of()));
    }

    public long lastRemembered(String kind) {
        List<Long> ids = createdIds.get(kind);
        if (ids == null || ids.isEmpty()) {
            throw new IllegalStateException("이 시나리오에서 만든 " + kind + "이(가) 없다.");
        }
        return ids.get(ids.size() - 1);
    }

    public static int amount(String text) {
        return Integer.parseInt(text.replace(",", ""));
    }

    /**
     * "1, 2, 3" 같은 번호 목록을 읽는다.
     */
    public static List<Long> ids(String text) {
        return Arrays.stream(text.split(", "))
            .map(Long::valueOf)
            .toList();
    }
}
