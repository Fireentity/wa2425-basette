package it.unipd.dei.webapp.util;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonParser;
import it.unipd.dei.webapp.parser.JsonDeserializer;
import it.unipd.dei.webapp.parser.ParsedJson;
import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonDeserializerNullabilityTest {

    // Shared JSON factory used across tests.
    private static final JsonFactory FACTORY = new JsonFactory();

    // -------------------------------------------------------------------------
    // Common Enum used in several tests.
    // -------------------------------------------------------------------------
    public enum TestEnum {ONE, TWO}

    // -------------------------------------------------------------------------
    // Model Classes
    // -------------------------------------------------------------------------

    /**
     * A fully nullable model that tests all primitive types.
     * All fields are allowed to be null when deserialized.
     */
    public record NullablePrimitiveModel(
            String stringField,
            Integer integerField,
            Short shortField,
            Byte byteField,
            Long longField,
            Float floatField,
            Double doubleField,
            Boolean booleanField,
            TestEnum enumField
    ) {
        public static final JsonDeserializer<NullablePrimitiveModel> PARSER =
                new JsonDeserializer<>(NullablePrimitiveModel::create)
                        .addString("stringField", true)
                        .addInt("integerField", true)
                        .addInt("shortField", true)
                        .addInt("byteField", true)
                        .addInt("longField", true)
                        .addDouble("floatField", true)
                        .addDouble("doubleField", true)
                        .addBoolean("booleanField", true)
                        .addEnum("enumField", TestEnum.class, true);

        private static NullablePrimitiveModel create(ParsedJson json) {
            return new NullablePrimitiveModel(
                    json.get("stringField"),
                    json.get("integerField"),
                    json.get("shortField"),
                    json.get("byteField"),
                    json.get("longField"),
                    json.get("floatField"),
                    json.get("doubleField"),
                    json.get("booleanField"),
                    json.get("enumField")
            );
        }
    }

    /**
     * A fully non‑nullable model that tests all primitive types.
     * When deserialized, none of the fields may be null.
     */
    public record NonNullablePrimitiveModel(
            String stringField,
            Integer integerField,
            Long longField,
            Float floatField,
            Double doubleField,
            Boolean booleanField,
            TestEnum enumField
    ) {
        public static final JsonDeserializer<NonNullablePrimitiveModel> PARSER =
                new JsonDeserializer<>(NonNullablePrimitiveModel::create)
                        .addString("stringField", false)
                        .addInt("integerField", false)
                        .addLong("longField", false)
                        .addDouble("doubleField", false)
                        .addBoolean("booleanField", false)
                        .addEnum("enumField", TestEnum.class, false);

        private static NonNullablePrimitiveModel create(ParsedJson json) {
            return new NonNullablePrimitiveModel(
                    json.get("stringField"),
                    json.get("integerField"),
                    json.get("longField"),
                    json.get("floatField"),
                    json.get("doubleField"),
                    json.get("booleanField"),
                    json.get("enumField")
            );
        }
    }

    /**
     * A composite model that contains a non-nullable name and a nullable nested object.
     */
    public record CompositeModel(
            String modelName,
            NestedDetailModel nestedModel
    ) {
        public static final JsonDeserializer<CompositeModel> PARSER =
                new JsonDeserializer<>(CompositeModel::create)
                        .addString("modelName", false)
                        .addObject("nestedModel", NestedDetailModel.PARSER, true);

        private static CompositeModel create(ParsedJson json) {
            return new CompositeModel(
                    json.get("modelName"),
                    json.get("nestedModel")
            );
        }
    }

    /**
     * A nested model used in composite tests.
     */
    public record NestedDetailModel(String detailDescription) {
        public static final JsonDeserializer<NestedDetailModel> PARSER =
                new JsonDeserializer<>(NestedDetailModel::create)
                        .addString("detailDescription", false);

        private static NestedDetailModel create(ParsedJson json) {
            return new NestedDetailModel(json.get("detailDescription"));
        }
    }

    /**
     * A model for deserializing a list of strings.
     * The container itself is non‑null while its elements are allowed to be null.
     */
    public record StringListModel(List<String> stringList) {
        public static final JsonDeserializer<StringListModel> PARSER =
                new JsonDeserializer<>(json -> new StringListModel(json.get("stringList")))
                        .addStringList("stringList", false, true);
    }

    /**
     * A model for deserializing a map of strings where map values are allowed to be null.
     */
    public record StringMapModel(Map<String, String> stringMap) {
        public static final JsonDeserializer<StringMapModel> PARSER =
                new JsonDeserializer<>(json -> new StringMapModel(json.get("stringMap")))
                        .addStringMap("stringMap", false, true);
    }

    /**
     * A model for deserializing a map of strings where map values must be non‑null.
     */
    public record NonNullableStringMapModel(Map<String, String> stringMap) {
        public static final JsonDeserializer<NonNullableStringMapModel> PARSER =
                new JsonDeserializer<>(json -> new NonNullableStringMapModel(json.get("stringMap")))
                        .addStringMap("stringMap", false, false);
    }

    /**
     * A simple model for a nullable floating point number.
     */
    public record NullableFloatingNumberModel(Double doubleNumber) {
        public static final JsonDeserializer<NullableFloatingNumberModel> PARSER =
                new JsonDeserializer<>(json -> new NullableFloatingNumberModel(json.get("doubleNumber")))
                        .addDouble("doubleNumber", true);
    }

    // -------------------------------------------------------------------------
    // Test Methods
    // -------------------------------------------------------------------------

    /**
     * Verifies that a NullablePrimitiveModel correctly deserializes when all fields are null.
     */
    @Test
    public void testNullablePrimitiveFields_AllNull() throws IOException {
        String json = "{" +
                "\"stringField\": null, " +
                "\"integerField\": null, " +
                "\"shortField\": null, " +
                "\"byteField\": null, " +
                "\"longField\": null, " +
                "\"floatField\": null, " +
                "\"doubleField\": null, " +
                "\"booleanField\": null, " +
                "\"enumField\": null" +
                "}";
        JsonParser parser = FACTORY.createParser(new StringReader(json));
        NullablePrimitiveModel model = NullablePrimitiveModel.PARSER.fromJson(parser);

        assertNull(model.stringField());
        assertNull(model.integerField());
        assertNull(model.shortField());
        assertNull(model.byteField());
        assertNull(model.longField());
        assertNull(model.floatField());
        assertNull(model.doubleField());
        assertNull(model.booleanField());
        assertNull(model.enumField());
    }

    /**
     * Verifies that a NonNullablePrimitiveModel correctly deserializes when valid non-null values are provided.
     */
    @Test
    public void testNonNullablePrimitiveFields_WithValidValues() throws IOException {
        String json = "{" +
                "\"stringField\": \"TestValue\", " +
                "\"integerField\": 123, " +
                "\"longField\": 9876543210, " +
                "\"doubleField\": 6.28, " +
                "\"booleanField\": true, " +
                "\"enumField\": \"TWO\"" +
                "}";
        JsonParser parser = FACTORY.createParser(new StringReader(json));
        NonNullablePrimitiveModel model = NonNullablePrimitiveModel.PARSER.fromJson(parser);

        assertEquals("TestValue", model.stringField());
        assertEquals(Integer.valueOf(123), model.integerField());
        assertEquals(Long.valueOf(9876543210L), model.longField());
        assertEquals(Double.valueOf(6.28), model.doubleField());
        assertTrue(model.booleanField());
        assertEquals(TestEnum.TWO, model.enumField());
    }

    /**
     * Verifies that a NonNullablePrimitiveModel throws an exception when a non-nullable field (here, stringField)
     * is given a null value.
     */
    @Test(expected = JsonParseException.class)
    public void testNonNullablePrimitiveFields_WithNullValueForStringField() throws IOException {
        String json = "{" +
                "\"stringField\": null, " +
                "\"integerField\": 123, " +
                "\"shortField\": 12, " +
                "\"byteField\": 5, " +
                "\"longField\": 9876543210, " +
                "\"floatField\": 3.14, " +
                "\"doubleField\": 6.28, " +
                "\"booleanField\": true, " +
                "\"enumField\": \"TWO\"" +
                "}";
        JsonParser parser = FACTORY.createParser(new StringReader(json));
        NonNullablePrimitiveModel.PARSER.fromJson(parser);
    }

    /**
     * Verifies that a CompositeModel correctly deserializes when the nested object is null.
     */
    @Test
    public void testCompositeModel_WithNullNestedObject() throws IOException {
        String json = "{" +
                "\"modelName\": \"CompositeTest\", " +
                "\"nestedModel\": null" +
                "}";
        JsonParser parser = FACTORY.createParser(new StringReader(json));
        CompositeModel model = CompositeModel.PARSER.fromJson(parser);

        assertEquals("CompositeTest", model.modelName());
        assertNull(model.nestedModel());
    }

    /**
     * Verifies that a StringListModel correctly deserializes a list that contains null elements.
     */
    @Test
    public void testStringListModel_WithNullableElements() throws IOException {
        String json = "{" +
                "\"stringList\": [\"firstElement\", null, \"thirdElement\"]" +
                "}";
        JsonParser parser = FACTORY.createParser(new StringReader(json));
        StringListModel model = StringListModel.PARSER.fromJson(parser);
        List<String> list = model.stringList();

        assertEquals(3, list.size());
        assertEquals("firstElement", list.get(0));
        assertNull(list.get(1));
        assertEquals("thirdElement", list.get(2));
    }

    /**
     * Verifies that a StringMapModel correctly deserializes a map with some null values.
     */
    @Test
    public void testStringMapModel_WithNullableValues() throws IOException {
        String json = "{" +
                "\"stringMap\": {\"firstKey\": \"firstValue\", \"secondKey\": null}" +
                "}";
        JsonParser parser = FACTORY.createParser(new StringReader(json));
        StringMapModel model = StringMapModel.PARSER.fromJson(parser);
        Map<String, String> map = model.stringMap();

        assertEquals("firstValue", map.get("firstKey"));
        assertNull(map.get("secondKey"));
    }

    /**
     * Verifies that a NonNullableStringMapModel throws an exception when one of its values is null.
     */
    @Test(expected = JsonParseException.class)
    public void testNonNullableStringMapModel_ThrowsExceptionForNullValue() throws IOException {
        String json = "{" +
                "\"stringMap\": {\"onlyKey\": null}" +
                "}";
        JsonParser parser = FACTORY.createParser(new StringReader(json));
        NonNullableStringMapModel.PARSER.fromJson(parser);
    }

    /**
     * Verifies that the NullableFloatingNumberModel correctly deserializes a null floating number.
     */
    @Test
    public void testNullableDoubleModel_WithNullValue() throws IOException {
        String json = "{\"doubleNumber\": null}";
        JsonParser parser = FACTORY.createParser(new StringReader(json));
        NullableFloatingNumberModel model = NullableFloatingNumberModel.PARSER.fromJson(parser);
        assertNull(model.doubleNumber);
    }
}
