package it.unipd.dei.webapp.rest.resources.parameters.uri;

import it.unipd.dei.webapp.rest.resources.parameters.UriParameterValidator;

import java.util.function.Consumer;

/**
 * A URI parameter validator that ensures a given parameter, when interpreted as an integer,
 * falls within a specified inclusive range.
 * <p>
 * This class implements the {@code UriParameterValidator} interface and validates that a query parameter meets all of the following criteria:
 * <ul>
 *   <li>The parameter, when parsed as an integer, lies within the range defined by {@code min} and {@code max} (inclusive).</li>
 *   <li>If the parameter is not allowed to be null (i.e. {@code nullable} is {@code false}), a null value will cause validation to fail.</li>
 *   <li>If the parameter is not a valid integer, validation fails and an error message is issued.</li>
 * </ul>
 * If any of these conditions are not met, an appropriate error message is forwarded to the provided error consumer.
 * </p>
 *
 * @see UriParameterValidator
 */
public class IntRangeUriParameter implements UriParameterValidator {

    /**
     * Indicates whether the URI parameter is allowed to be null.
     */
    private final boolean nullable;

    /**
     * The maximum allowable integer value (inclusive).
     */
    private final int max;

    /**
     * The minimum allowable integer value (inclusive).
     */
    private final int min;

    /**
     * Constructs a new {@code IntRangeUriParameter} with the specified nullability and range.
     *
     * @param nullable {@code true} if the parameter is allowed to be null; {@code false} otherwise.
     * @param max      the maximum integer value (inclusive) allowed.
     * @param min      the minimum integer value (inclusive) allowed.
     */
    public IntRangeUriParameter(boolean nullable, int max, int min) {
        this.nullable = nullable;
        this.max = max;
        this.min = min;
    }


    /**
     * Validates that the provided URI parameter is a valid integer within the specified range.
     * <p>
     * The validation process is as follows:
     * <ul>
     *   <li>The parameter is parsed as an integer.</li>
     *   <li>If the parsed value is within the range [{@code min}, {@code max}], the method returns {@code true}.</li>
     *   <li>If the value is outside this range, an error message is sent to the error consumer and {@code false} is returned.</li>
     *   <li>If the parameter cannot be parsed as an integer due to a {@code NumberFormatException}, an error is reported and {@code false} is returned.</li>
     *   <li>If a {@code NullPointerException} occurs (i.e., the parameter is null) and null values are not allowed, an error is reported and {@code false} is returned; if null is allowed, the method returns {@code true}.</li>
     * </ul>
     * </p>
     *
     * @param errorConsumer a consumer for outputting error messages if the validation fails.
     * @param parameter     the URI parameter value as a string.
     * @return {@code true} if the parameter is either null (when allowed) or represents an integer within the range;
     *         {@code false} otherwise.
     */
    @Override
    public boolean validate(Consumer<String> errorConsumer, String parameter) {
        try {
            int value = Integer.parseInt(parameter);
            if(max >= value && min <= value) {
                return true;
            }
            errorConsumer.accept("Parameter " + parameter + " is in range [" + min + "," + max + "]");
            return false;
        } catch (NumberFormatException e) {
            errorConsumer.accept("Parameter " + parameter + " was expected to be an integer");
            return false;
        } catch (NullPointerException e) {
            if(nullable) {
                return true;
            }
            errorConsumer.accept("Parameter " + parameter + " must be not null");
            return false;
        }
    }
}
