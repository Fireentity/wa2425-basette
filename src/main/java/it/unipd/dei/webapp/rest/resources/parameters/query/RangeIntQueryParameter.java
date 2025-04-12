package it.unipd.dei.webapp.rest.resources.parameters.query;

import it.unipd.dei.webapp.rest.resources.parameters.QueryParameterValidator;

import java.util.function.Consumer;


/**
 * A validator for query parameters that are expected to represent integers within a specified range.
 * <p>
 * This class implements the {@code QueryParameterValidator} interface to validate that a given query string parameter
 * can be parsed as an integer and that its value falls within a specified inclusive range. The parameters for the range
 * (minimum and maximum values) are provided during construction. Additionally, it enforces whether the parameter is allowed
 * to be null.
 * </p>
 * <p>
 * If the parameter is required and is null, an error message is delivered to the provided {@code Consumer<String>}. If the
 * parameter is non-null but cannot be parsed as an integer, or if it is outside the defined range, an appropriate error
 * message is sent to the error consumer.
 * </p>
 */
public class RangeIntQueryParameter implements QueryParameterValidator {

    /**
     * The name of the query parameter being validated.
     */
    private final String name;

    /**
     * Indicates whether the query parameter is allowed to be null.
     * If {@code false}, the parameter must be provided.
     */
    private final boolean nullable;

    /**
     * The maximum allowable integer value (inclusive) for the query parameter.
     */
    private final int max;

    /**
     * The minimum allowable integer value (inclusive) for the query parameter.
     */
    private final int min;

    /**
     * Constructs a new {@code RangeIntQueryParameter} with the specified name, nullability, and range.
     *
     * @param name     the name of the query parameter to validate.
     * @param nullable {@code true} if the parameter is allowed to be null; {@code false} otherwise.
     * @param max      the maximum allowable value (inclusive).
     * @param min      the minimum allowable value (inclusive).
     */
    public RangeIntQueryParameter(String name, boolean nullable, int max, int min) {
        this.name = name;
        this.nullable = nullable;
        this.max = max;
        this.min = min;
    }

    /**
     * Returns the name of the query parameter.
     *
     * @return the parameter name.
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * Validates that the provided query parameter is a valid integer within the specified range.
     * <p>
     * If the parameter is not allowed to be null and is null, an error message is passed to the
     * {@code errorConsumer} and the method returns {@code false}. Otherwise, it attempts to parse the parameter
     * as an integer. If the integer value is within the range defined by {@code min} and {@code max} (inclusive),
     * the method returns {@code true}. If the value is outside that range, or if the parameter is not a valid integer,
     * an error message is sent to the error consumer and the method returns {@code false}.
     * </p>
     *
     * @param errorConsumer a consumer that accepts error messages; used to output the reason for validation failure.
     * @param parameter     the value of the query parameter as a string.
     * @return {@code true} if the parameter is valid (or null when allowed) and lies within the defined range;
     *         {@code false} otherwise.
     */
    @Override
    public boolean validate(Consumer<String> errorConsumer, String parameter) {

        if(!nullable && parameter == null) {
            errorConsumer.accept("Query string parameter '" + name + "' must be not null");
            return false;
        }

        try {
            int value = Integer.parseInt(parameter);
            if(max >= value && min <= value) {
                return true;
            }
            errorConsumer.accept("Query string parameter '" + name + "' must in range [" + min + "," + max + "]");
            return false;
        } catch (NumberFormatException e) {
            errorConsumer.accept("Query string parameter '" + name + "' was expected to be an integer");
            return false;
        }
    }
}
