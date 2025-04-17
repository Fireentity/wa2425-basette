package it.unipd.dei.webapp.util;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;
import it.unipd.dei.webapp.parser.JsonSerializer;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.util.*;

import static org.junit.Assert.*;

public class JsonSerializerTest {

    // --- Helper Types for Testing ---
    public enum Color { RED, GREEN, BLUE }

    public static class NestedModel {
        public String info;

        public NestedModel(String info) {
            this.info = info;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof NestedModel)) return false;
            NestedModel that = (NestedModel) o;
            return Objects.equals(info, that.info);
        }

        @Override
        public int hashCode() {
            return Objects.hash(info);
        }
    }

    public static class TestModel {
        public int id;
        public String name;
        public boolean active;
        public Color color;
        public List<String> tags;
        public Map<String, Integer> scores;
        public NestedModel nested;

        public TestModel(int id, String name, boolean active, Color color,
                         List<String> tags, Map<String, Integer> scores, NestedModel nested) {
            this.id = id;
            this.name = name;
            this.active = active;
            this.color = color;
            this.tags = tags;
            this.scores = scores;
            this.nested = nested;
        }

        // equals and hashCode implementations should be here.
    }

    // --- Static Final Serializer for TestModel ---
    public static final JsonSerializer<TestModel> TEST_MODEL_SERIALIZER =
            new JsonSerializer<TestModel>()
                    .addInt("id", m -> m.id)
                    .addString("name", m -> m.name)
                    .addBoolean("active", m -> m.active)
                    .addEnum("color", m -> m.color)
                    .addStringList("tags", m -> m.tags)
                    .addIntMap("scores", m -> m.scores)
                    .addObject("nested",
                            new JsonSerializer<>() {{
                                addString("info", nm -> nm.info);
                            }},
                            m -> m.nested);

    // --- Tests ---
    @Test
    public void testBasicSerialization() throws IOException {
        TestModel model = new TestModel(
                1,
                "Test",
                true,
                Color.GREEN,
                Arrays.asList("tag1", "tag2"),
                Collections.singletonMap("a", 100),
                new NestedModel("nested info")
        );
        StringWriter sw = new StringWriter();
        JsonGenerator generator = new JsonFactory().createGenerator(sw);
        TEST_MODEL_SERIALIZER.toJson(model, generator);
        generator.close();

        String expectedJson = "{\"id\":1," +
                "\"name\":\"Test\"," +
                "\"active\":true," +
                "\"color\":\"GREEN\"," +
                "\"tags\":[\"tag1\",\"tag2\"]," +
                "\"scores\":{\"a\":100}," +
                "\"nested\":{\"info\":\"nested info\"}}";
        assertEquals(expectedJson, sw.toString());
    }
}
