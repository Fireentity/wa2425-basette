package it.unipd.dei.webapp.rest.resources.parameters.query;

import it.unipd.dei.webapp.rest.resources.parameters.QueryParameterValidator;

import java.util.function.Consumer;

/**
 * A validator for query parameters that are expected to be strings.
 * <p>
 * This class implements the {@code QueryParameterValidator} interface to verify that a given query parameter,
 * which is represented as a string, meets basic requirements. These requirements include:
 * ensuring that the parameter is not null if null values are not allowed, and if provided,
 * confirming that the parameter is not empty when it is required.
 * </p>
 * <p>
 * If a parameter is invalid, an appropriate error message is delivered to the provided {@code Consumer<String>}.
 * </p>
 */
public class StringQueryParameter implements QueryParameterValidator {

    /**
     * The name of the query parameter to be validated.
     */
    private final String name;

    /**
     * Indicates whether the query parameter is allowed to be null.
     */
    private final boolean nullable;

    /**
     * Specifies whether a non-null value is required even if the parameter is provided.
     * When {@code true}, if the parameter is provided, it must not be empty.
     */
    private final boolean required;

    /**
     * Constructs a new {@code StringQueryParameter} with the specified name, nullability, and required flag.
     *
     * @param name     the name of the query parameter.
     * @param nullable {@code true} if the parameter is allowed to be null; {@code false} otherwise.
     * @param required {@code true} if the parameter must not be empty when provided; {@code false} otherwise.
     */
    public StringQueryParameter(String name, boolean nullable, boolean required) {
        this.name = name;
        this.nullable = nullable;
        this.required = required;
    }

    /**
     * Returns the name of the query parameter.
     *
     * @return the query parameter name.
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * Validates the provided query parameter string.
     * <p>
     * If the parameter is not allowed to be null and is {@code null}, an error message is sent to the provided
     * {@code errorConsumer} and the method returns {@code false}. Additionally, if the parameter is non-null
     * but empty and the parameter is required, an error message is sent. Otherwise, the parameter is considered valid.
     * </p>
     *
     * @param errorConsumer a consumer for error messages in case validation fails.
     * @param parameter     the query parameter value to validate.
     * @return {@code true} if the parameter is valid; {@code false} otherwise.
     */
    @Override
    public boolean validate(Consumer<String> errorConsumer, String parameter) {
        if(parameter == null && !nullable) {
            errorConsumer.accept("Parameter " + parameter + " must be not null");
            return false;
        }
        if(parameter != null && parameter.isEmpty() && required) {
            errorConsumer.accept("Parameter " + parameter + " is empty");
            return false;
        }

        return true;
    }
}
