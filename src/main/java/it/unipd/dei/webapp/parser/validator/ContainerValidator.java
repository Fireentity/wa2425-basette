package it.unipd.dei.webapp.parser.validator;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

import java.io.IOException;

/**
 * A JSON validator that checks whether the current token represents a JSON container type:
 * either an object (<code>{ }</code>) or an array (<code>[ ]</code>), with optional support for {@code null}.
 * <p>
 * This validator is used during deserialization to ensure that a field is a valid JSON structure (object or array),
 * such as a nested object or collection.
 * </p>
 */
public class ContainerValidator implements Validator {
    /**
     * Whether {@code null} is considered valid for the expected container field.
     */
    private final boolean nullable;

    /**
     * The expected JSON token type (e.g., START_OBJECT or START_ARRAY).
     */
    private final JsonToken tokenToValidate;

    /**
     * Creates a validator for JSON objects (i.e., values starting with <code>{</code>), typically used for maps.
     *
     * @param nullable {@code true} if {@code null} values are allowed.
     * @return a new {@code ContainerValidator} instance configured for objects.
     */
    public static ContainerValidator mapValidator(boolean nullable) {
        return new ContainerValidator(nullable, JsonToken.START_OBJECT);
    }


    /**
     * Creates a validator for JSON arrays (i.e., values starting with <code>[</code>), typically used for lists.
     *
     * @param nullable {@code true} if {@code null} values are allowed.
     * @return a new {@code ContainerValidator} instance configured for arrays.
     */
    public static ContainerValidator listValidator(boolean nullable) {
        return new ContainerValidator(nullable, JsonToken.START_ARRAY);
    }

    /**
     * Alias for {@link #mapValidator(boolean)} to clarify intent when validating nested object fields.
     *
     * @param nullable {@code true} if {@code null} values are allowed.
     * @return a new {@code ContainerValidator} instance configured for objects.
     */
    public static ContainerValidator objectValidator(boolean nullable) {
        return new ContainerValidator(nullable, JsonToken.START_OBJECT);
    }


    /**
     * Constructs a new {@code ContainerValidator}.
     *
     * @param nullable         whether {@code null} is an acceptable value.
     * @param tokenToValidate  the expected starting token type (e.g., {@code JsonToken.START_OBJECT} or {@code START_ARRAY}).
     */
    private ContainerValidator(boolean nullable, JsonToken tokenToValidate) {
        this.nullable = nullable;
        this.tokenToValidate = tokenToValidate;
    }

    /**
     * Validates that the current JSON token matches the expected container type or is {@code null} if allowed.
     *
     * @param currentJsonToken  the token currently being processed by the parser.
     * @param jsonParser        the JSON parser used for parsing.
     * @return {@code true} if the token is valid for the expected type or {@code null} is allowed and present;
     *         {@code false} otherwise.
     * @throws IOException if an I/O error occurs while reading from the parser.
     */
    @Override
    public String validate(JsonToken currentJsonToken, JsonParser jsonParser) throws IOException {
        if (currentJsonToken == JsonToken.VALUE_NULL && nullable) {
            return null;
        }

        if (currentJsonToken == tokenToValidate) {
            return null;
        }
        return Validator.reportError(currentJsonToken) +
                        " " + tokenToValidate.asString() + (nullable ? " or null was expected." : " was expected.");
    }

    @Override
    public String postValidate(Object fieldValue) {
        if(nullable) {
            return null;
        }
        return fieldValue == null ? "The field was omitted but a non null value was expected." : null;
    }
}
