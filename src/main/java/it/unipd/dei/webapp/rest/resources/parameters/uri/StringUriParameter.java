package it.unipd.dei.webapp.rest.resources.parameters.uri;

import it.unipd.dei.webapp.rest.resources.parameters.UriParameterValidator;

import java.util.function.Consumer;

/**
 * A URI parameter validator for string parameters.
 * <p>
 * This class implements the {@code UriParameterValidator} interface to validate that a provided URI parameter,
 * interpreted as a string, meets certain conditions. The validation rules are as follows:
 * <ul>
 *   <li>If the parameter is {@code null} and null values are not allowed (i.e., {@code nullable} is {@code false}),
 *       validation fails.</li>
 *   <li>If the parameter is not {@code null} but is an empty string and a value is required (i.e., {@code required} is {@code true}),
 *       validation fails.</li>
 *   <li>If none of these conditions are violated, the parameter is deemed valid.</li>
 * </ul>
 * </p>
 * <p>
 * In case of validation failure, an appropriate error message is delivered to the provided {@code Consumer<String>}.
 * </p>
 *
 * @see UriParameterValidator
 */
public class StringUriParameter implements UriParameterValidator {

    /**
     * Indicates whether the URI parameter is allowed to be {@code null}.
     */
    private final boolean nullable;

    /**
     * Specifies whether a non-null, non-empty value is required.
     */
    private final boolean required;

    /**
     * Constructs a new {@code StringUriParameter} with the specified nullability and requirement constraints.
     *
     * @param nullable {@code true} if the parameter is allowed to be null; {@code false} otherwise.
     * @param required {@code true} if the parameter must not be empty when provided; {@code false} otherwise.
     */
    public StringUriParameter(boolean nullable, boolean required) {
        this.nullable = nullable;
        this.required = required;
    }


    /**
     * Validates the provided URI parameter as a string.
     * <p>
     * The validation rules are as follows:
     * <ul>
     *   <li>If the parameter is {@code null} and null values are not allowed, an error message is sent
     *       to the error consumer and the method returns {@code false}.</li>
     *   <li>If the parameter is not {@code null} but is empty and a value is required, an error message is sent
     *       and the method returns {@code false}.</li>
     *   <li>Otherwise, the parameter is considered valid and the method returns {@code true}.</li>
     * </ul>
     * </p>
     *
     * @param errorConsumer a consumer that accepts error messages in case the parameter fails validation.
     * @param parameter the URI parameter to validate.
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
