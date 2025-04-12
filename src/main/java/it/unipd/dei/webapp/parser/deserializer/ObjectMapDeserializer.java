package it.unipd.dei.webapp.parser.deserializer;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import it.unipd.dei.webapp.parser.FieldDeserializer;
import it.unipd.dei.webapp.parser.JsonDeserializer;
import it.unipd.dei.webapp.parser.validator.ContainerValidator;
import it.unipd.dei.webapp.parser.validator.Validator;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
/**
 * A deserializer for a map of nested objects in JSON.
 * <p>
 * This class expects a JSON object where each key is a field name (string)
 * and each value is a JSON object to be deserialized using the provided {@link JsonDeserializer}.
 * </p>
 * <p>
 * It supports optional nullability and uses a {@link ContainerValidator} to ensure the structure is correct.
 * </p>
 */
public class ObjectMapDeserializer implements FieldDeserializer {

    /**
     * The deserializer used to process each value in the map.
     */
    private final JsonDeserializer<?> deserializer;

    /**
     * A validator that ensures the structure is a JSON object or null if allowed.
     */
    private final ContainerValidator mapValidator;

    /**
     * The name of the field being deserialized, used for error reporting.
     */
    private final String fieldName;

    /**
     * Constructs a new {@code ObjectMapDeserializer}.
     *
     * @param deserializer the deserializer used for each value in the JSON object.
     * @param fieldName    the name of the field being deserialized.
     * @param nullable     {@code true} if the field can be {@code null}; {@code false} otherwise.
     */
    public ObjectMapDeserializer(JsonDeserializer<?> deserializer, String fieldName, boolean nullable) {
        this.deserializer = deserializer;
        this.mapValidator = ContainerValidator.mapValidator(nullable);
        this.fieldName = fieldName;
    }

    /**
     * Deserializes a JSON object into a {@code Map<String, Object>}, using the nested deserializer
     * for each value.
     *
     * @param jsonParser    the JSON parser positioned at the object token.
     * @return a {@code Map<String, Object>} representing the parsed key-value pairs.
     * @throws IOException              if an I/O error occurs during reading.
     * @throws IllegalArgumentException if validation fails.
     */
    @Override
    public Object fromJson(JsonParser jsonParser) throws IOException {
        JsonToken currentJsonToken = jsonParser.getCurrentToken();
        String error = mapValidator.validate(currentJsonToken, jsonParser);

        if(error != null) {
            throw new JsonParseException(jsonParser,  "Invalid token found for field '" + fieldName + "'. " + error);
        }

        jsonParser.nextToken();
        Map<String, Object> map = new HashMap<>();
        while (jsonParser.currentToken() != JsonToken.END_OBJECT) {
            String fieldName = jsonParser.getCurrentName();
            jsonParser.nextToken();
            map.put(fieldName, deserializer.fromJson(jsonParser));
        }
        return map;
    }

    @Override
    public Validator getValidator() {
        return mapValidator;
    }
}
