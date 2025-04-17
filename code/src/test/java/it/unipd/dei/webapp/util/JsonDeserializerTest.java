package it.unipd.dei.webapp.util;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import it.unipd.dei.webapp.parser.JsonDeserializer;
import org.junit.Test;

import java.io.IOException;
import java.util.Objects;

import static org.junit.Assert.*;

public class JsonDeserializerTest {

    // A simple enum used for testing.
    public enum Color { RED, GREEN, BLUE }

    // A simple model used for deserialization.
    public static class TestModel {
        public int id;
        public String name;
        public boolean active;
        public Color color;

        public TestModel(int id, String name, boolean active, Color color) {
            this.id = id;
            this.name = name;
            this.active = active;
            this.color = color;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof TestModel)) return false;
            TestModel that = (TestModel) o;
            return id == that.id &&
                   active == that.active &&
                   Objects.equals(name, that.name) &&
                   color == that.color;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name, active, color);
        }
    }

    @Test
    public void testBasicDeserialization() throws IOException {
        String json = "{" +
                "\"id\":10," +
                "\"name\":\"Deser\"," +
                "\"active\":false," +
                "\"color\":\"BLUE\"" +
                "}";
        // Create a JsonDeserializer that builds a TestModel from ParsedJson.
        JsonDeserializer<TestModel> deserializer = new JsonDeserializer<>(parsedJson -> {
            Integer id = parsedJson.get("id");
            String name = parsedJson.get("name");
            Boolean active = parsedJson.get("active");
            Color colorStr = parsedJson.get("color");
            return new TestModel(id, name, active, colorStr);
        });
        // Add field deserializers (all NOT NULL)
        deserializer.addInt("id", false)
                    .addString("name", false)
                    .addBoolean("active", false)
                    .addEnum("color", Color.class, false);

        JsonFactory factory = new JsonFactory();
        JsonParser parser = factory.createParser(json);
        TestModel model = deserializer.fromJson(parser);

        assertEquals(10, model.id);
        assertEquals("Deser", model.name);
        assertFalse(model.active);
        assertEquals(Color.BLUE, model.color);
    }
}
