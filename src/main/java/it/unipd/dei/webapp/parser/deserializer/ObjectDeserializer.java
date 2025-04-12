package it.unipd.dei.webapp.parser.deserializer;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import it.unipd.dei.webapp.parser.FieldDeserializer;
import it.unipd.dei.webapp.parser.JsonDeserializer;
import it.unipd.dei.webapp.parser.validator.ContainerValidator;
import it.unipd.dei.webapp.parser.validator.Validator;

import java.io.IOException;

/**
 * A deserializer for nested JSON objects using a delegated {@link JsonDeserializer}.
 * <p>
 * This class handles the validation and deserialization of structured fields (i.e., JSON objects)
 * within a parent JSON structure. It supports optional nullability and integrates with
 * custom deserialization logic for the nested object type {@code T}.
 * </p>
 *
 * @param <T> the type of object being deserialized.
 */
public class ObjectDeserializer<T> implements FieldDeserializer {

    /**
     * The deserializer used to convert the nested JSON object into a {@code T} instance.
     */
    private final JsonDeserializer<T> deserializer;

    /**
     * Validator for ensuring the token is a valid JSON object (or null if allowed).
     */
    private final ContainerValidator validator;

    /**
     * The name of the field being deserialized (used for error messages).
     */
    private final String fieldName;

    /**
     * Constructs a new {@code ObjectDeserializer}.
     *
     * @param fieldName    the name of the field to deserialize.
     * @param deserializer the delegate deserializer to handle the nested object.
     * @param nullable     whether {@code null} is an allowed value for this field.
     */
    public ObjectDeserializer(String fieldName, JsonDeserializer<T> deserializer, boolean nullable) {
        this.deserializer = deserializer;
        this.validator = ContainerValidator.objectValidator(nullable);
        this.fieldName = fieldName;
    }


    /**
     * Deserializes a nested object from the JSON stream using the configured delegate.
     * <p>
     * Validates the current token using a {@link ContainerValidator} and either delegates to
     * the nested deserializer or returns {@code null} if null is allowed.
     * </p>
     *
     * @param jsonParser    the JSON parser positioned at the field value.
     * @return the deserialized object or {@code null}, depending on input and configuration.
     * @throws IOException              if an I/O error occurs during parsing.
     * @throws IllegalArgumentException if validation fails.
     */
    @Override
    public Object fromJson(JsonParser jsonParser) throws IOException {
        JsonToken currentJsonToken = jsonParser.getCurrentToken();
        String error = validator.validate(currentJsonToken, jsonParser);
        if(error != null) {
            throw new JsonParseException(jsonParser,  "Invalid token found for field '" + fieldName + "'. " + error);
        }

        if(currentJsonToken == JsonToken.VALUE_NULL) {
            return null;
        }

        return deserializer.fromJson(jsonParser);
    }

    @Override
    public Validator getValidator() {
        return validator;
    }
}
