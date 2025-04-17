package it.unipd.dei.webapp.rest.resources.parameters.query;

import it.unipd.dei.webapp.rest.resources.parameters.QueryParameterValidator;

import java.util.function.Consumer;

/**
 * A validator for query parameters that are expected to represent integer values.
 * <p>
 * This class implements the {@code QueryParameterValidator} interface to validate that a given query string parameter
 * can be parsed as an integer. It also enforces whether the parameter is allowed to be null or must be non-null.
 * </p>
 * <p>
 * When a parameter is required and is not provided (i.e., it is null), an appropriate error message is delivered to the
 * provided {@code Consumer<String>}. If the parameter is provided but cannot be parsed as an integer, a distinct error
 * message is sent to the error consumer.
 * </p>
 *
 * <p>
 * This validator is particularly useful for REST API endpoints where certain query parameters must be numeric.
 * </p>
 */
public class IntQueryParameter implements QueryParameterValidator {

    /**
     * The name of the query parameter being validated.
     */
    private final String name;

    /**
     * Specifies whether the query parameter is allowed to be null.
     * If set to {@code false}, the parameter must be provided and cannot be null.
     */
    private final boolean nullable;

    /**
     * Constructs a new {@code IntQueryParameter} with the specified parameter name and nullability.
     *
     * @param name     the name of the query parameter to validate.
     * @param nullable {@code true} if the parameter is allowed to be null; {@code false} otherwise.
     */
    public IntQueryParameter(String name, boolean nullable) {
        this.name = name;
        this.nullable = nullable;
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
     * Validates that the provided query parameter is a valid integer.
     * <p>
     * If the parameter is not allowed to be null and is indeed null, an error message is passed to the
     * {@code errorConsumer} and the method returns {@code false}. Otherwise, it attempts to convert the parameter
     * to an {@link Integer}. If the conversion is successful, the method returns {@code true}; if a {@link NumberFormatException}
     * is thrown, an error message is passed to the {@code errorConsumer} and {@code false} is returned.
     * </p>
     *
     * @param errorConsumer a consumer that accepts error messages; used to output the reason for validation failure.
     * @param parameter     the value of the query parameter as a string.
     * @return {@code true} if the parameter is either valid or null (when allowed); {@code false} otherwise.
     */
    @Override
    public boolean validate(Consumer<String> errorConsumer, String parameter) {

        if(!nullable && parameter == null) {
            errorConsumer.accept("Query string parameter '" + name + "' must be not null");
            return false;
        }

        try {
            Integer.parseInt(parameter);
            return true;
        } catch (NumberFormatException e) {
            errorConsumer.accept("Query string parameter '" + name + "' was expected to be an integer");
            return false;
        }
    }
}
