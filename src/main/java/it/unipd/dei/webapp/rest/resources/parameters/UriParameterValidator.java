package it.unipd.dei.webapp.rest.resources.parameters;

import java.util.function.Consumer;

/**
 * Interface for URI parameter validation.
 *
 * Implementations must check if the provided parameter meets the required criteria.
 * The validate method returns true if the parameter is valid and false otherwise.
 * In the event of validation failure, an appropriate error message should be reported
 * via the supplied error consumer.
 */
public interface UriParameterValidator {

    /**
     * Validates the given URI parameter.
     *
     * @param errorConsumer a consumer to receive error messages if the parameter is invalid.
     * @param parameter the URI parameter as a string.
     * @return true if the parameter is valid, false otherwise.
     */
    boolean validate(Consumer<String> errorConsumer, String parameter);
}
