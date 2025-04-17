package it.unipd.dei.webapp.util;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import it.unipd.dei.webapp.parser.ResourceJsonParser;
import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Objects;

import static org.junit.Assert.*;

public class ResourceJsonParserTest {

    public enum Color { RED, GREEN, BLUE }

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
    public void testRoundTrip() throws IOException {
        TestModel original = new TestModel(5, "RoundTrip", true, Color.RED);

        ResourceJsonParser<TestModel> parser = new ResourceJsonParser<>(parsedJson -> {
            Integer id = parsedJson.get("id");
            String name = parsedJson.get("name");
            Boolean active = parsedJson.get("active");
            Color colorStr = parsedJson.get("color");
            return new TestModel(id, name, active, colorStr);
        });

        // Use the provided delegate methods.
        parser.addIntNotNull("id", m -> m.id)
              .addStringNotNull("name", m -> m.name)
              .addBooleanNotNull("active", m -> m.active)
              .addEnumNotNull("color", Color.class, m -> m.color);

        StringWriter sw = new StringWriter();
        JsonGenerator generator = new JsonFactory().createGenerator(sw);
        parser.toJson(original, generator);
        generator.close();
        String json = sw.toString();

        // Now read back the JSON.
        JsonParser jparser = new JsonFactory().createParser(new StringReader(json));
        TestModel roundTripped = parser.fromJson(jparser);

        assertEquals(original, roundTripped);
    }
}
