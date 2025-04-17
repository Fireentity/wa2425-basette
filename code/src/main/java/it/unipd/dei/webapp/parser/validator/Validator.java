package it.unipd.dei.webapp.parser.validator;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

import java.io.IOException;

/**
 * Interface representing a validator for JSON values during parsing.
 * <p>
 * Implementations of this interface are responsible for checking whether a given JSON token
 * and its value match the expected format or type, and for reporting any validation errors.
 * </p>
 */
public interface Validator {

    /**
     * Validates a JSON token using the provided parser.
     *
     * @param currentJsonToken  the current JSON token being validated.
     * @param jsonParser        the parser positioned at the token.
     * @return {@code true} if the value is valid, {@code false} otherwise.
     * @throws IOException if an I/O error occurs during validation.
     */
    String validate(JsonToken currentJsonToken, JsonParser jsonParser) throws IOException;

    /**
     * Validates a deserialized field usually for checking nullability constraints if the field was omitted in the json.
     *
     * @param fieldValue        the parser positioned at the token.
     * @return {@code true} if the value is valid, {@code false} otherwise.
     */
    String postValidate(Object fieldValue);

    /**
     * Returns a standardized error message for an unexpected or invalid JSON token.
     *
     * @param token the JSON token encountered.
     * @return a human-readable error message describing why the token is invalid.
     */
    static String reportError(JsonToken token) {
        return switch (token) {
            // Valid object start.
            case START_OBJECT -> " Validation failed. Object value found.";

            // Null value encountered.
            case VALUE_NULL -> " Validation failed. Null value found.";

            // Token not available.
            case NOT_AVAILABLE -> " Validation failed. Value not available.";

            // An array is encountered.
            case START_ARRAY -> " Validation failed. Array value found.";

            // End of an object is unexpected.
            case END_OBJECT -> " Validation failed. Unexpected end of object.";

            // End of an array is unexpected.
            case END_ARRAY -> " Validation failed. Unexpected end of array.";

            // Field name encountered where an object was expected.
            case FIELD_NAME -> " Validation failed. Field name found.";

            // Primitive value: String encountered.
            case VALUE_STRING -> " Validation failed. String value found.";

            // Primitive value: Integer encountered.
            case VALUE_NUMBER_INT -> " Validation failed. Integer value found.";

            // Primitive value: Float encountered.
            case VALUE_NUMBER_FLOAT -> " Validation failed. Float value found.";

            // Primitive value: Boolean encountered.
            case VALUE_TRUE, VALUE_FALSE -> " Validation failed. Boolean value found.";

            // Embedded object encountered.
            case VALUE_EMBEDDED_OBJECT -> " Validation failed. Embedded object value found.";
        };
    }
}
