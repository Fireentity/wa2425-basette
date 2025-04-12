package it.unipd.dei.webapp.rest.resources.parameters.uri;

import it.unipd.dei.webapp.rest.resources.parameters.UriParameterValidator;

import java.util.function.Consumer;

/**
 * A URI parameter validator that checks if a given parameter can be parsed as an integer.
 * <p>
 * This class implements the {@code UriParameterValidator} interface. It attempts to parse the provided
 * parameter using {@code Integer.parseInt(String)} and returns {@code true} if successful. Otherwise,
 * it delivers an error message through the provided {@code Consumer<String>} and returns {@code false}.
 * </p>
 * <p>
 * The validation process is as follows:
 * <ul>
 *   <li>If the parameter can be successfully parsed as an integer, the method returns {@code true}.</li>
 *   <li>If parsing fails due to a {@code NumberFormatException}, an error message is sent to the error consumer and the method returns {@code false}.</li>
 * </ul>
 * </p>
 *
 * @see UriParameterValidator
 */
public class IntUriParameter implements UriParameterValidator {

    /**
     * Validates that the provided URI parameter is a valid integer.
     * <p>
     * The method attempts to convert the given parameter to an integer.
     * <ul>
     *   <li>If parsing succeeds, the parameter is valid and the method returns {@code true}.</li>
     *   <li>If parsing fails and a {@code NumberFormatException} is thrown, an error message is delivered to
     *       the provided error consumer and the method returns {@code false}.</li>
     * </ul>
     * </p>
     *
     * @param errorConsumer a consumer for error messages if the parameter fails validation.
     * @param parameter     the URI parameter to validate.
     * @return {@code true} if the parameter is a valid integer; {@code false} otherwise.
     */
    @Override
    public boolean validate(Consumer<String> errorConsumer, String parameter) {
        try {
            Integer.parseInt(parameter);
            return true;
        } catch (NumberFormatException e) {
            errorConsumer.accept("Parameter " + parameter + " was expected to be an integer");
            return false;
        }
    }
}
