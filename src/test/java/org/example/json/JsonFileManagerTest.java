package org.example.json;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonFileManagerTest {

    @TempDir
    Path tempDir;

    private JsonFileManager fileManager;

    @BeforeEach
    void setUp() {
        fileManager = new JsonFileManager();
    }

    @Test
    void save_load_Map() {
        File file = tempDir.resolve("test.json").toFile();
        Map<String, Object> data = Map.of("name", "홍길동", "age", 30);

        fileManager.saveMap(data, file);
        Map<String, Object> loaded = fileManager.loadAsMap(file);

        assertEquals("홍길동", loaded.get("name"));
        assertEquals(30, loaded.get("age"));
    }

    @Test
    void save_load_List() {
        File file = tempDir.resolve("list.json").toFile();
        List<Map<String, Object>> list = List.of(
                Map.of("id", 1, "value", "A"),
                Map.of("id", 2, "value", "B")
        );

        fileManager.saveList(list, file);
        List<Map<String, Object>> loaded = fileManager.loadAsList(file);

        assertEquals(2, loaded.size());
        assertEquals(1, loaded.get(0).get("id"));
        assertEquals("B", loaded.get(1).get("value"));
    }

    @Test
    void save_load_POJO() {
        File file = tempDir.resolve("pojo.json").toFile();
        SampleRecord record = new SampleRecord("테스트", 99);

        fileManager.save(record, file);
        SampleRecord loaded = fileManager.load(file, SampleRecord.class);

        assertEquals("테스트", loaded.getName());
        assertEquals(99, loaded.getScore());
    }

    @Test
    void save_경로문자열_자동디렉터리생성() {
        String path = tempDir.resolve("subdir/nested/output.json").toString();
        fileManager.save(Map.of("key", "value"), path);

        assertTrue(new File(path).exists());
    }

    @Test
    void load_경로문자열() {
        String path = tempDir.resolve("string_path.json").toString();
        fileManager.save(Map.of("hello", "world"), path);

        Map<String, Object> loaded = fileManager.loadAsMap(path);
        assertEquals("world", loaded.get("hello"));
    }

    @Test
    void exists_파일존재확인() {
        File file = tempDir.resolve("exists.json").toFile();
        assertFalse(fileManager.exists(file));

        fileManager.save(Map.of("x", 1), file);
        assertTrue(fileManager.exists(file));
    }

    @Test
    void delete_파일삭제() {
        File file = tempDir.resolve("delete_me.json").toFile();
        fileManager.save(Map.of("x", 1), file);
        assertTrue(fileManager.exists(file));

        fileManager.delete(file);
        assertFalse(fileManager.exists(file));
    }

    @Test
    void load_파일없음_예외발생() {
        File missing = tempDir.resolve("missing.json").toFile();
        assertThrows(JsonException.class, () -> fileManager.loadAsMap(missing));
    }

    @Test
    void prettyPrint_false_저장() {
        JsonFileManager compact = new JsonFileManager(false);
        File file = tempDir.resolve("compact.json").toFile();
        compact.save(Map.of("a", 1, "b", 2), file);

        assertTrue(file.exists());
        Map<String, Object> loaded = fileManager.loadAsMap(file);
        assertEquals(1, loaded.get("a"));
    }

    // ── 테스트용 내부 클래스 ─────────────────────────────────────

    static class SampleRecord {
        private String name;
        private int score;

        public SampleRecord() {}

        public SampleRecord(String name, int score) {
            this.name = name;
            this.score = score;
        }

        public String getName() { return name; }
        public int getScore() { return score; }
    }
}
