package it.unipd.dei.webapp.parser.validator;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

import java.io.IOException;

/**
 * A JSON validator that checks whether a value is a valid string representation of an enum constant.
 * <p>
 * This class is typically used during deserialization to ensure a field is a valid enum name
 * within the given {@link Enum} type. Optionally, {@code null} values may be accepted.
 * </p>
 *
 * @param <T> the enum type to validate against.
 */
public class EnumValidator<T extends Enum<T>> implements Validator {

    /**
     * The enum class used for validation.
     */
    private final Class<T> clazz;

    /**
     * Whether {@code null} is considered a valid value.
     */
    private final boolean nullable;

    /**
     * Constructs a new {@code EnumValidator}.
     *
     * @param clazz    the enum type this validator checks against.
     * @param nullable {@code true} if {@code null} is allowed; {@code false} if only enum constants are valid.
     */
    public EnumValidator(Class<T> clazz, boolean nullable) {
        this.clazz = clazz;
        this.nullable = nullable;
    }

    /**
     * Validates that the current JSON token represents a valid enum constant (as a string), or {@code null} if allowed.
     *
     * @param currentJsonToken  the current JSON token to validate.
     * @param jsonParser        the parser used to extract the token's value.
     * @return {@code true} if the token is valid; {@code false} otherwise.
     * @throws IOException if an I/O error occurs during parsing.
     */
    @Override
    public String validate(JsonToken currentJsonToken, JsonParser jsonParser) throws IOException {
        if (currentJsonToken == JsonToken.VALUE_NULL && nullable) {
            return null;
        }

        if (currentJsonToken != JsonToken.VALUE_STRING) {
            return Validator.reportError(currentJsonToken) +
                            " VALUE_STRING " + (nullable ? " or null was expected." : " was expected.");
        }

        try {
            Enum.valueOf(clazz,jsonParser.getValueAsString());
            return null;
        } catch (IllegalArgumentException e) {
            return Validator.reportError(currentJsonToken) + " A constant of the enumeration was expected.";
        }
    }

    @Override
    public String postValidate(Object fieldValue) {
        if(nullable) {
            return null;
        }
        return fieldValue == null ? "The field was omitted but a non null value was expected." : null;
    }
}
