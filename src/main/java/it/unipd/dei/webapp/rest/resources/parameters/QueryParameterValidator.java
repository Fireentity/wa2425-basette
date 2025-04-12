package it.unipd.dei.webapp.rest.resources.parameters;

import java.util.function.Consumer;

/**
 * Defines a contract for validating query parameters.
 * <p>
 * Implementations of this interface are responsible for providing the name of the query
 * parameter to be validated and for performing the validation logic itself. The validation
 * process should use the provided {@code Consumer<String>} to relay error messages in case
 * the parameter does not meet the required criteria.
 * </p>
 * <p>
 * In particular:
 * <ul>
 *   <li>{@link #getName()} returns the name of the query parameter.</li>
 *   <li>{@link #validate(Consumer, String)} checks whether the parameter is valid and returns {@code true} if it is valid, or {@code false} otherwise.</li>
 * </ul>
 * </p>
 */
public interface QueryParameterValidator {
    String getName();
    boolean validate(Consumer<String> errorConsumer, String parameter);
}
