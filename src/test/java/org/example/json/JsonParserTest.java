package org.example.json;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonParserTest {

    private JsonParser parser;

    @BeforeEach
    void setUp() {
        parser = new JsonParser();
    }

    @Test
    void fromJson_단순객체_파싱() {
        String json = "{\"name\":\"홍길동\",\"age\":30}";
        Map<String, Object> result = parser.toMap(json);

        assertEquals("홍길동", result.get("name"));
        assertEquals(30, result.get("age"));
    }

    @Test
    void fromJson_배열_파싱() {
        String json = "[{\"id\":1,\"value\":\"A\"},{\"id\":2,\"value\":\"B\"}]";
        List<Map<String, Object>> list = parser.toList(json);

        assertEquals(2, list.size());
        assertEquals(1, list.get(0).get("id"));
        assertEquals("B", list.get(1).get("value"));
    }

    @Test
    void fromJson_POJO_파싱() {
        String json = "{\"name\":\"테스트\",\"score\":95}";
        SampleData data = parser.fromJson(json, SampleData.class);

        assertEquals("테스트", data.getName());
        assertEquals(95, data.getScore());
    }

    @Test
    void fromJson_제네릭_리스트_파싱() {
        String json = "[{\"name\":\"A\",\"score\":80},{\"name\":\"B\",\"score\":90}]";
        List<SampleData> list = parser.fromJson(json, new TypeReference<List<SampleData>>() {});

        assertEquals(2, list.size());
        assertEquals("A", list.get(0).getName());
        assertEquals(90, list.get(1).getScore());
    }

    @Test
    void toNode_트리탐색() {
        String json = "{\"user\":{\"name\":\"김철수\",\"roles\":[\"ADMIN\",\"USER\"]}}";
        JsonNode root = parser.toNode(json);

        assertEquals("김철수", root.path("user").path("name").asText());
        assertEquals("ADMIN", root.path("user").path("roles").get(0).asText());
    }

    @Test
    void toJson_직렬화() {
        SampleData data = new SampleData("직렬화테스트", 100);
        String json = parser.toJson(data);

        assertTrue(json.contains("\"name\":\"직렬화테스트\""));
        assertTrue(json.contains("\"score\":100"));
    }

    @Test
    void toPrettyJson_들여쓰기출력() {
        Map<String, Object> map = Map.of("key", "value");
        String pretty = parser.toPrettyJson(map);

        assertTrue(pretty.contains("\n"));
    }

    @Test
    void fromJson_잘못된_JSON_예외발생() {
        assertThrows(JsonException.class, () -> parser.toMap("not-json"));
    }

    // ── 테스트용 내부 클래스 ─────────────────────────────────────

    static class SampleData {
        private String name;
        private int score;

        public SampleData() {}

        public SampleData(String name, int score) {
            this.name = name;
            this.score = score;
        }

        public String getName() { return name; }
        public int getScore() { return score; }
    }
}
