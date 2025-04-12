package it.unipd.dei.webapp.parser.validator;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

import java.io.IOException;

/**
 * A JSON value validator that checks whether a value is a valid boolean (i.e., {@code true} or {@code false}),
 * with optional support for {@code null} values.
 * <p>
 * This class implements the {@link Validator} interface and is typically used during custom deserialization
 * to enforce that a field is of boolean type.
 * </p>
 */
public class BooleanValidator implements Validator {

    /**
     * Whether {@code null} is considered a valid value for the boolean field.
     */
    private final boolean nullable;

    /**
     * Constructs a new {@code BooleanValidator}.
     *
     * @param nullable {@code true} if {@code null} is an acceptable value; {@code false} if only boolean values are allowed.
     */
    public BooleanValidator(boolean nullable) {
        this.nullable = nullable;
    }

    /**
     * Validates that the current JSON token is either a boolean or (optionally) {@code null}.
     *
     * @param currentJsonToken the current token read by the JSON parser.
     * @param jsonParser       the Jackson {@code JsonParser} providing access to the token.
     * @return {@code true} if the token is valid according to the validator's rules, {@code false} otherwise.
     * @throws IOException if an error occurs while reading from the parser.
     */
    @Override
    public String validate(JsonToken currentJsonToken, JsonParser jsonParser) throws IOException {
        if (currentJsonToken == JsonToken.VALUE_NULL && nullable) {
            return null;
        }

        if (currentJsonToken == JsonToken.VALUE_TRUE || currentJsonToken == JsonToken.VALUE_FALSE) {
            return null;
        }

        return Validator.reportError(currentJsonToken) +
                " VALUE_BOOLEAN" + (nullable ? " or null was expected." : " was expected.");
    }

    @Override
    public String postValidate(Object fieldValue) {
        if (nullable) {
            return null;
        }
        return fieldValue == null ? "The field was omitted but a non null value was expected." : null;
    }
}
