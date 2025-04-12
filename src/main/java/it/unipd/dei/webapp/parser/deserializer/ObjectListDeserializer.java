package it.unipd.dei.webapp.parser.deserializer;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import it.unipd.dei.webapp.parser.FieldDeserializer;
import it.unipd.dei.webapp.parser.JsonDeserializer;
import it.unipd.dei.webapp.parser.validator.ContainerValidator;
import it.unipd.dei.webapp.parser.validator.Validator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * A deserializer for a list of nested objects in JSON.
 * <p>
 * This class reads a JSON array and uses a delegated {@link JsonDeserializer} to deserialize each object
 * within the array. It validates the field as a list structure and supports optional nullability.
 * </p>
 */
public class ObjectListDeserializer implements FieldDeserializer {
    /**
     * The deserializer used to convert each element of the list.
     */
    private final JsonDeserializer<?> deserializer;

    /**
     * Validator to ensure the field is a JSON array and optionally nullable.
     */
    private final ContainerValidator mapValidator;

    /**
     * The name of the field being deserialized, used for error reporting.
     */
    private final String fieldName;

    /**
     * Constructs an {@code ObjectListDeserializer}.
     *
     * @param deserializer the deserializer to apply to each object in the list.
     * @param fieldName    the name of the field being deserialized.
     * @param nullable     whether {@code null} is an acceptable value for this field.
     */
    public ObjectListDeserializer(JsonDeserializer<?> deserializer, String fieldName, boolean nullable) {
        this.deserializer = deserializer;
        this.mapValidator = ContainerValidator.listValidator(nullable);
        this.fieldName = fieldName;
    }

    /**
     * Deserializes a JSON array into a list of objects using the configured element deserializer.
     *
     * @param jsonParser    the Jackson parser positioned at the array token.
     * @return a {@code List<Object>} where each item is deserialized using the element deserializer.
     * @throws IOException              if an I/O error occurs while reading from the parser.
     * @throws IllegalArgumentException if the JSON token is invalid for this field.
     */
    @Override
    public Object fromJson(JsonParser jsonParser) throws IOException {
        JsonToken currentJsonToken = jsonParser.getCurrentToken();
        String error = mapValidator.validate(currentJsonToken, jsonParser);
        if (error != null) {
            throw new JsonParseException(jsonParser,  "Invalid token found for field '" + fieldName + "'. " + error);
        }

        jsonParser.nextToken();
        List<Object> list = new ArrayList<>();
        while (jsonParser.currentToken() != JsonToken.END_ARRAY) {
            if (jsonParser.getCurrentToken() == JsonToken.START_OBJECT) {
                list.add(deserializer.fromJson(jsonParser));
            }
            jsonParser.nextToken();
        }
        return list;
    }

    @Override
    public Validator getValidator() {
        return mapValidator;
    }
}
