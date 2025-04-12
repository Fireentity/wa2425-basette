package it.unipd.dei.webapp.parser.deserializer;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonParser;
import it.unipd.dei.webapp.parser.FieldDeserializer;
import it.unipd.dei.webapp.parser.JsonType;
import it.unipd.dei.webapp.parser.validator.Validator;
import it.unipd.dei.webapp.util.JsonUtil;

import java.io.IOException;

/**
 * A deserializer for primitive JSON values such as integers, booleans, doubles, strings, and longs.
 * <p>
 * This class uses a {@link JsonType} to determine how to parse the value, and a {@link Validator}
 * to ensure the input meets type and structural expectations. It is typically used during
 * field-level deserialization in custom resource parsers.
 * </p>
 */
public class PrimitiveDeserializer implements FieldDeserializer {

    /**
     * The name of the field being deserialized, used for error reporting.
     */
    private final String fieldName;

    /**
     * The type of the primitive value to parse (e.g., INT, STRING).
     */
    private final JsonType type;

    /**
     * The validator to apply to the token before parsing.
     */
    private final Validator validator;

    /**
     * Creates a deserializer for an integer field.
     *
     * @param fieldName the name of the field.
     * @param validator the validator to apply before parsing.
     * @return a {@code PrimitiveDeserializer} configured for integers.
     */
    public static PrimitiveDeserializer intDeserializer(String fieldName, Validator validator) {
        return new PrimitiveDeserializer(fieldName, JsonType.INT, validator);
    }

    /**
     * Creates a deserializer for a long field.
     *
     * @param fieldName the name of the field.
     * @param validator the validator to apply before parsing.
     * @return a {@code PrimitiveDeserializer} configured for longs.
     */
    public static PrimitiveDeserializer longDeserializer(String fieldName, Validator validator) {
        return new PrimitiveDeserializer(fieldName, JsonType.LONG, validator);
    }

    /**
     * Creates a deserializer for a boolean field.
     *
     * @param fieldName the name of the field.
     * @param validator the validator to apply before parsing.
     * @return a {@code PrimitiveDeserializer} configured for booleans.
     */
    public static PrimitiveDeserializer booleanDeserializer(String fieldName, Validator validator) {
        return new PrimitiveDeserializer(fieldName, JsonType.BOOLEAN, validator);
    }

    /**
     * Creates a deserializer for a double field.
     *
     * @param fieldName the name of the field.
     * @param validator the validator to apply before parsing.
     * @return a {@code PrimitiveDeserializer} configured for doubles.
     */
    public static PrimitiveDeserializer doubleDeserializer(String fieldName, Validator validator) {
        return new PrimitiveDeserializer(fieldName, JsonType.DOUBLE, validator);
    }

    /**
     * Creates a deserializer for a string field.
     *
     * @param fieldName the name of the field.
     * @param validator the validator to apply before parsing.
     * @return a {@code PrimitiveDeserializer} configured for strings.
     */
    public static PrimitiveDeserializer stringDeserializer(String fieldName, Validator validator) {
        return new PrimitiveDeserializer(fieldName, JsonType.STRING, validator);
    }

    /**
     * Constructs a {@code PrimitiveDeserializer} with the given configuration.
     *
     * @param fieldName the name of the field.
     * @param type      the expected JSON type to parse.
     * @param validator the validator to apply before parsing.
     */
    public PrimitiveDeserializer(String fieldName, JsonType type, Validator validator) {
        this.fieldName = fieldName;
        this.type = type;
        this.validator = validator;
    }

    /**
     * Deserializes a primitive value from JSON.
     * <p>
     * This method validates the current token using the configured validator, and then parses the value
     * using {@link JsonUtil#parse(JsonType, JsonParser)}.
     * </p>
     *
     * @param jsonParser    the JSON parser positioned at the field value.
     * @return the deserialized value as an {@code Object} (Integer, String, Boolean, etc.).
     * @throws IOException              if an I/O error occurs during parsing.
     * @throws IllegalArgumentException if validation fails.
     */
    @Override
    public Object fromJson(JsonParser jsonParser) throws IOException {
        String error = validator.validate(jsonParser.currentToken(),jsonParser);
        if(error != null) {
            throw new JsonParseException(jsonParser,  "Invalid token found for field '" + fieldName + "'. " + error);
        }
        return JsonUtil.parse(type, jsonParser);
    }

    @Override
    public Validator getValidator() {
        return validator;
    }
}
