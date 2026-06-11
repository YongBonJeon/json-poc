package org.example.json;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * JSON 문자열 / 파일 / 스트림을 Java 객체로 파싱하는 유틸리티 클래스.
 */
public class JsonParser {

    private final ObjectMapper mapper;

    public JsonParser() {
        this.mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    /** 내부 ObjectMapper를 직접 커스터마이징할 때 사용 */
    public JsonParser(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    // ── String 파싱 ──────────────────────────────────────────────

    /** JSON 문자열 → 지정 클래스 객체 */
    public <T> T fromJson(String json, Class<T> type) {
        try {
            return mapper.readValue(json, type);
        } catch (IOException e) {
            throw new JsonException("JSON 파싱 실패: " + e.getMessage(), e);
        }
    }

    /** JSON 문자열 → 제네릭 타입 객체 (List<T>, Map<K,V> 등) */
    public <T> T fromJson(String json, TypeReference<T> typeRef) {
        try {
            return mapper.readValue(json, typeRef);
        } catch (IOException e) {
            throw new JsonException("JSON 파싱 실패: " + e.getMessage(), e);
        }
    }

    /** JSON 문자열 → Map<String, Object> */
    public Map<String, Object> toMap(String json) {
        return fromJson(json, new TypeReference<Map<String, Object>>() {});
    }

    /** JSON 배열 문자열 → List<Map<String, Object>> */
    public List<Map<String, Object>> toList(String json) {
        return fromJson(json, new TypeReference<List<Map<String, Object>>>() {});
    }

    /** JSON 문자열 → JsonNode (트리 탐색용) */
    public JsonNode toNode(String json) {
        try {
            return mapper.readTree(json);
        } catch (IOException e) {
            throw new JsonException("JsonNode 파싱 실패: " + e.getMessage(), e);
        }
    }

    // ── File 파싱 ────────────────────────────────────────────────

    /** JSON 파일 → 지정 클래스 객체 */
    public <T> T fromFile(File file, Class<T> type) {
        try {
            return mapper.readValue(file, type);
        } catch (IOException e) {
            throw new JsonException("파일 파싱 실패 [" + file.getPath() + "]: " + e.getMessage(), e);
        }
    }

    /** JSON 파일 → 제네릭 타입 객체 */
    public <T> T fromFile(File file, TypeReference<T> typeRef) {
        try {
            return mapper.readValue(file, typeRef);
        } catch (IOException e) {
            throw new JsonException("파일 파싱 실패 [" + file.getPath() + "]: " + e.getMessage(), e);
        }
    }

    /** JSON 파일 경로(문자열) → 지정 클래스 객체 */
    public <T> T fromFile(String path, Class<T> type) {
        return fromFile(new File(path), type);
    }

    /** JSON 파일 → Map<String, Object> */
    public Map<String, Object> fileToMap(File file) {
        return fromFile(file, new TypeReference<Map<String, Object>>() {});
    }

    /** JSON 배열 파일 → List<Map<String, Object>> */
    public List<Map<String, Object>> fileToList(File file) {
        return fromFile(file, new TypeReference<List<Map<String, Object>>>() {});
    }

    // ── InputStream 파싱 ─────────────────────────────────────────

    /** InputStream → 지정 클래스 객체 */
    public <T> T fromStream(InputStream stream, Class<T> type) {
        try {
            return mapper.readValue(stream, type);
        } catch (IOException e) {
            throw new JsonException("스트림 파싱 실패: " + e.getMessage(), e);
        }
    }

    /** InputStream → 제네릭 타입 객체 */
    public <T> T fromStream(InputStream stream, TypeReference<T> typeRef) {
        try {
            return mapper.readValue(stream, typeRef);
        } catch (IOException e) {
            throw new JsonException("스트림 파싱 실패: " + e.getMessage(), e);
        }
    }

    // ── 직렬화 ──────────────────────────────────────────────────

    /** 객체 → JSON 문자열 */
    public String toJson(Object obj) {
        try {
            return mapper.writeValueAsString(obj);
        } catch (IOException e) {
            throw new JsonException("직렬화 실패: " + e.getMessage(), e);
        }
    }

    /** 객체 → 들여쓰기된 JSON 문자열 */
    public String toPrettyJson(Object obj) {
        try {
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (IOException e) {
            throw new JsonException("직렬화 실패: " + e.getMessage(), e);
        }
    }

    public ObjectMapper getMapper() {
        return mapper;
    }
}
