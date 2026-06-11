package org.example.json;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * JSON 파일 읽기 / 쓰기를 담당하는 유틸리티 클래스.
 * <p>
 * 저장 시 부모 디렉터리가 없으면 자동으로 생성한다.
 */
public class JsonFileManager {

    private final ObjectMapper mapper;
    private final boolean prettyPrint;

    public JsonFileManager() {
        this(true);
    }

    public JsonFileManager(boolean prettyPrint) {
        this.prettyPrint = prettyPrint;
        this.mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public JsonFileManager(ObjectMapper mapper, boolean prettyPrint) {
        this.mapper = mapper;
        this.prettyPrint = prettyPrint;
    }

    // ── 저장 ────────────────────────────────────────────────────

    /** 객체를 JSON 파일로 저장 */
    public void save(Object data, File file) {
        ensureParentDirs(file);
        try {
            if (prettyPrint) {
                mapper.writerWithDefaultPrettyPrinter().writeValue(file, data);
            } else {
                mapper.writeValue(file, data);
            }
        } catch (IOException e) {
            throw new JsonException("파일 저장 실패 [" + file.getPath() + "]: " + e.getMessage(), e);
        }
    }

    /** 객체를 JSON 파일로 저장 (경로 문자열) */
    public void save(Object data, String path) {
        save(data, new File(path));
    }

    /** Map을 JSON 파일로 저장 */
    public void saveMap(Map<String, ?> map, File file) {
        save(map, file);
    }

    /** List를 JSON 파일로 저장 */
    public void saveList(List<?> list, File file) {
        save(list, file);
    }

    // ── 읽기 ────────────────────────────────────────────────────

    /** JSON 파일 → 지정 클래스 객체 */
    public <T> T load(File file, Class<T> type) {
        assertExists(file);
        try {
            return mapper.readValue(file, type);
        } catch (IOException e) {
            throw new JsonException("파일 읽기 실패 [" + file.getPath() + "]: " + e.getMessage(), e);
        }
    }

    /** JSON 파일 → 지정 클래스 객체 (경로 문자열) */
    public <T> T load(String path, Class<T> type) {
        return load(new File(path), type);
    }

    /** JSON 파일 → 제네릭 타입 객체 */
    public <T> T load(File file, TypeReference<T> typeRef) {
        assertExists(file);
        try {
            return mapper.readValue(file, typeRef);
        } catch (IOException e) {
            throw new JsonException("파일 읽기 실패 [" + file.getPath() + "]: " + e.getMessage(), e);
        }
    }

    /** JSON 파일 → Map<String, Object> */
    public Map<String, Object> loadAsMap(File file) {
        return load(file, new TypeReference<Map<String, Object>>() {});
    }

    /** JSON 파일 → Map<String, Object> (경로 문자열) */
    public Map<String, Object> loadAsMap(String path) {
        return loadAsMap(new File(path));
    }

    /** JSON 배열 파일 → List<Map<String, Object>> */
    public List<Map<String, Object>> loadAsList(File file) {
        return load(file, new TypeReference<List<Map<String, Object>>>() {});
    }

    /** JSON 배열 파일 → List<Map<String, Object>> (경로 문자열) */
    public List<Map<String, Object>> loadAsList(String path) {
        return loadAsList(new File(path));
    }

    // ── 존재 확인 / 삭제 ────────────────────────────────────────

    public boolean exists(File file) {
        return file.exists() && file.isFile();
    }

    public boolean exists(String path) {
        return exists(new File(path));
    }

    public boolean delete(File file) {
        return file.delete();
    }

    public boolean delete(String path) {
        return delete(new File(path));
    }

    // ── 내부 헬퍼 ───────────────────────────────────────────────

    private void ensureParentDirs(File file) {
        Path parent = Paths.get(file.getAbsolutePath()).getParent();
        if (parent != null && !Files.exists(parent)) {
            try {
                Files.createDirectories(parent);
            } catch (IOException e) {
                throw new JsonException("디렉터리 생성 실패 [" + parent + "]: " + e.getMessage(), e);
            }
        }
    }

    private void assertExists(File file) {
        if (!file.exists()) {
            throw new JsonException("파일이 존재하지 않습니다: " + file.getPath());
        }
    }

    public ObjectMapper getMapper() {
        return mapper;
    }
}
