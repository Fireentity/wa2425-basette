package it.unipd.dei.webapp.parser.deserializer;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonParser;
import it.unipd.dei.webapp.parser.FieldDeserializer;
import it.unipd.dei.webapp.parser.validator.Validator;

import java.io.IOException;

/**
 * A deserializer for enum values represented as strings in JSON.
 * <p>
 * This class uses a {@link Validator} to ensure the input is a valid string
 * (or {@code null} if allowed), and converts it into a specific enum constant
 * of type {@code T} using {@link Enum#valueOf(Class, String)}.
 * </p>
 *
 * @param <T> the enum type this deserializer handles.
 */
public class EnumDeserializer<T extends Enum<T>> implements FieldDeserializer {

    /**
     * The name of the field being deserialized (used for error messages).
     */
    private final String fieldName;

    /**
     * The validator used to check the JSON token type and nullability.
     */
    private final Validator validator;

    /**
     * The expected enum class.
     */
    private final Class<T> clazz;

    /**
     * Constructs a new {@code EnumDeserializer}.
     *
     * @param fieldName the name of the field being deserialized.
     * @param clazz     the enum class to convert the string into.
     * @param validator a validator that ensures the input is a valid string or null.
     */
    public EnumDeserializer(String fieldName, Class<T> clazz, Validator validator) {
        this.fieldName = fieldName;
        this.clazz = clazz;
        this.validator = validator;
    }

    /**
     * Deserializes a JSON string into an enum constant of type {@code T}.
     * <p>
     * If the token is not valid (e.g., not a string or not allowed to be null),
     * an error is reported via the {@code errorConsumer}, and an exception is thrown.
     * </p>
     *
     * @param jsonParser    the parser positioned at the value to deserialize.
     * @return the corresponding enum constant, or {@code null} if null is allowed and present.
     * @throws IOException              if an I/O error occurs while reading.
     * @throws IllegalArgumentException if validation fails or the enum constant is not recognized.
     */
    @Override
    public Object fromJson(JsonParser jsonParser) throws IOException {
        String error = validator.validate(jsonParser.currentToken(), jsonParser);
        if (error != null) {
            throw new JsonParseException(jsonParser, "Invalid token found for field '" + fieldName + "'. " + error);
        }
        if (jsonParser.getValueAsString() == null) {
            return null;
        }
        return Enum.valueOf(clazz, jsonParser.getValueAsString());
    }

    @Override
    public Validator getValidator() {
        return validator;
    }
}
