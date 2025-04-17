package it.unipd.dei.webapp.parser.deserializer;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import it.unipd.dei.webapp.parser.FieldDeserializer;
import it.unipd.dei.webapp.parser.JsonType;
import it.unipd.dei.webapp.parser.validator.ContainerValidator;
import it.unipd.dei.webapp.parser.validator.Validator;
import it.unipd.dei.webapp.util.JsonUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * A deserializer for JSON arrays of primitive values (e.g., integers, booleans, strings, doubles).
 * <p>
 * This class validates the array structure, checks each element using a provided {@link Validator},
 * and parses the elements based on their {@link JsonType}.
 * </p>
 */
public class PrimitiveListDeserializer implements FieldDeserializer {

    /**
     * Validator that checks whether the current token is a valid JSON array or null (if allowed).
     */
    private final ContainerValidator listValidator;

    /**
     * Validator applied to each element in the array.
     */
    private final Validator validator;

    /**
     * The type of primitive value to parse from the array (e.g., INT, STRING).
     */
    private final JsonType type;
    private final String fieldName;

    /**
     * Creates a deserializer for a list of integers.
     *
     * @param validator validator for individual integer elements.
     * @param nullable  whether the entire list can be {@code null}.
     * @return a {@code PrimitiveListDeserializer} for integer lists.
     */
    public static PrimitiveListDeserializer intListDeserializer(String fieldName, Validator validator, boolean nullable) {
        return new PrimitiveListDeserializer(fieldName, validator, JsonType.INT, nullable);
    }

    /**
     * Creates a deserializer for a list of booleans.
     *
     * @param validator validator for individual boolean elements.
     * @param nullable  whether the entire list can be {@code null}.
     * @return a {@code PrimitiveListDeserializer} for boolean lists.
     */
    public static PrimitiveListDeserializer booleanListDeserializer(String fieldName, Validator validator, boolean nullable) {
        return new PrimitiveListDeserializer(fieldName, validator, JsonType.BOOLEAN, nullable);
    }

    /**
     * Creates a deserializer for a list of doubles.
     *
     * @param validator validator for individual double elements.
     * @param nullable  whether the entire list can be {@code null}.
     * @return a {@code PrimitiveListDeserializer} for double lists.
     */
    public static PrimitiveListDeserializer doubleListDeserializer(String fieldName, Validator validator, boolean nullable) {
        return new PrimitiveListDeserializer(fieldName, validator, JsonType.DOUBLE, nullable);
    }

    /**
     * Creates a deserializer for a list of strings.
     *
     * @param validator validator for individual string elements.
     * @param nullable  whether the entire list can be {@code null}.
     * @return a {@code PrimitiveListDeserializer} for string lists.
     */
    public static PrimitiveListDeserializer stringListDeserializer(String fieldName, Validator validator, boolean nullable) {
        return new PrimitiveListDeserializer(fieldName, validator, JsonType.STRING, nullable);
    }

    /**
     * Private constructor used by the factory methods.
     *
     * @param validator validator for individual elements.
     * @param type      the expected primitive type.
     * @param nullable  whether {@code null} is allowed as the entire list.
     */
    // Not allowing keys to be null for this implementation
    private PrimitiveListDeserializer(String fieldName, Validator validator, JsonType type, boolean nullable) {
        this.type = type;
        this.validator = validator;
        this.listValidator = ContainerValidator.listValidator(nullable);
        this.fieldName = fieldName;
    }

    /**
     * Deserializes a JSON array of primitive values into a {@code List<Object>}.
     *
     * @param jsonParser    the JSON parser positioned at the array token.
     * @return a {@code List<Object>} containing deserialized primitive values.
     *         May return {@code null} if the list itself is null and nullable.
     * @throws IOException              if an I/O error occurs while parsing.
     * @throws IllegalArgumentException if structure or element validation fails.
     */
    @Override
    public Object fromJson(JsonParser jsonParser) throws IOException {
        JsonToken currentJsonToken = jsonParser.getCurrentToken();
        String error = listValidator.validate(currentJsonToken, jsonParser);
        if (error != null) {
            throw new JsonParseException(jsonParser, "Invalid token found for field '" + fieldName + "'. " + error);
        }

        if (currentJsonToken == JsonToken.VALUE_NULL) {
            return null;
        }

        List<Object> list = new ArrayList<>();
        while (jsonParser.nextToken() != JsonToken.END_ARRAY) {
            String nestedError = validator.validate(jsonParser.currentToken(), jsonParser);
            if (nestedError != null) {
                throw new JsonParseException(
                        jsonParser,
                        "Invalid token found for element of %d in list field '%s'. %s".formatted(
                                list.size() - 1,
                                fieldName,
                                nestedError
                        )
                );
            }

            list.add(JsonUtil.parse(type, jsonParser));
        }
        return list;
    }

    @Override
    public Validator getValidator() {
        return listValidator;
    }
}
