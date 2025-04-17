package it.unipd.dei.webapp.parser.validator;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

import java.io.IOException;

/**
 * A validator that checks whether a JSON value is a primitive of a specific type,
 * such as a string, integer, or floating-point number. It optionally supports {@code null} values.
 * <p>
 * This class is commonly used in deserialization to validate simple primitive values
 * and to generate clear, type-specific error messages when validation fails.
 * </p>
 */
public class PrimitiveValidator implements Validator {

    /**
     * Whether {@code null} is allowed as a valid input.
     */
    private final boolean nullable;

    /**
     * The expected JSON token type (e.g., {@code VALUE_STRING}, {@code VALUE_NUMBER_INT}).
     */
    private final JsonToken tokenValueToValidate;

    /**
     * Constructs a new {@code PrimitiveValidator} for the given token type and nullability.
     *
     * @param tokenValueToValidate the expected JSON token type.
     * @param nullable             {@code true} if {@code null} is an acceptable value.
     */
    private PrimitiveValidator(JsonToken tokenValueToValidate, boolean nullable) {
        this.nullable = nullable;
        this.tokenValueToValidate = tokenValueToValidate;
    }

    /**
     * Creates a validator for floating-point values.
     *
     * @param nullable whether {@code null} is allowed.
     * @return a new {@code PrimitiveValidator} for {@code VALUE_NUMBER_FLOAT}.
     */
    public static PrimitiveValidator floatingNumberValidator(boolean nullable) {
        return new PrimitiveValidator(JsonToken.VALUE_NUMBER_FLOAT, nullable);
    }

    /**
     * Creates a validator for integer (or short or long) values.
     *
     * @param nullable whether {@code null} is allowed.
     * @return a new {@code PrimitiveValidator} for {@code VALUE_NUMBER_INT}.
     */
    public static PrimitiveValidator numberValidator(boolean nullable) {
        return new PrimitiveValidator(JsonToken.VALUE_NUMBER_INT, nullable);
    }

    /**
     * Creates a validator for string values (e.g., {@code "hello"}).
     *
     * @param nullable whether {@code null} is allowed.
     * @return a new {@code PrimitiveValidator} for {@code VALUE_STRING}.
     */
    public static PrimitiveValidator stringValidator(boolean nullable) {
        return new PrimitiveValidator(JsonToken.VALUE_STRING, nullable);
    }

    /**
     * Validates that the current JSON token matches the expected primitive type,
     * or {@code null} if allowed.
     *
     * @param currentJsonToken  the current token in the JSON stream.
     * @param jsonParser        the parser positioned at the token.
     * @return {@code true} if the token is valid; {@code false} otherwise.
     * @throws IOException if an error occurs during parsing.
     */
    @Override
    public String validate(JsonToken currentJsonToken, JsonParser jsonParser) throws IOException {
        if (currentJsonToken == JsonToken.VALUE_NULL && nullable) {
            return null;
        }

        if (currentJsonToken == tokenValueToValidate) {
            return null;
        }

        return Validator.reportError(currentJsonToken) +
                " " + tokenValueToValidate + (isNullable() ? " or null was expected." : " was expected.");
    }

    /**
     * Indicates whether {@code null} is allowed by this validator.
     *
     * @return {@code true} if {@code null} is considered valid.
     */
    protected boolean isNullable() {
        return nullable;
    }

    @Override
    public String postValidate(Object fieldValue) {
        if(nullable) {
            return null;
        }
        return fieldValue == null ? "The field was omitted but a non null value was expected." : null;
    }
}
