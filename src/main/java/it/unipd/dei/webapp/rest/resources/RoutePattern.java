package it.unipd.dei.webapp.rest.resources;

import it.unipd.dei.webapp.rest.resources.parameters.QueryParameterValidator;
import it.unipd.dei.webapp.rest.resources.parameters.UriParameterValidator;
import it.unipd.dei.webapp.util.CheckedConsumer;
import jakarta.servlet.http.HttpServletRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Represents a route pattern for RESTful endpoints with support for URI path parameters
 * and query parameter validation.
 * <p>
 * Patterns are compiled into regular expressions and matched against incoming request URIs.
 * Supports extracting named parameters from the URI and validating query parameters using
 * provided validators.
 * </p>
 *
 * <p>Example pattern: <code>/match/{matchId}/replay</code></p>
 */
public class RoutePattern {

    /**
     * A list of validators applied to URI path parameters (e.g., /user/{id}).
     */
    private final List<UriParameterValidator> uriParameterValidators;

    /**
     * A list of validators applied to query parameters (e.g., ?page=1).
     */
    private final List<QueryParameterValidator> queryParameterValidators;

    /**
     * The list of parameter names.
     */
    private final List<String> paramNames;

    /**
     * The compiled regular expression pattern used to match the request URI.
     */
    private final Pattern pattern;

    /**
     * Creates a new {@code RoutePattern} instance with associated validators and pattern.
     *
     * @param uriParameterValidators   list of validators for URI path parameters.
     * @param queryParameterValidators list of validators for query parameters.
     * @param paramNames               list of parameter names in URI.
     * @param uriRegex                 the regular expression for matching the route.
     */
    public RoutePattern(
            List<UriParameterValidator> uriParameterValidators,
            List<QueryParameterValidator> queryParameterValidators,
            List<String> paramNames,
            String uriRegex) {
        pattern = Pattern.compile(uriRegex);
        this.uriParameterValidators = uriParameterValidators;
        this.queryParameterValidators = queryParameterValidators;
        this.paramNames = paramNames;
    }

    /**
     * Checks if the given URI matches this route pattern.
     *
     * @param uri the URI to match.
     * @return {@code true} if the URI matches; {@code false} otherwise.
     */
    public boolean matches(String uri) {
        Matcher matcher = pattern.matcher(uri);
        return matcher.find();
    }

    /**
     * Extracts parameter values from the URI if the pattern matches.
     * Also validates URI parameters using the registered validators.
     *
     * @param url           the incoming request URI.
     * @param errorConsumer a consumer to collect error messages during validation.
     * @return a map of parameter names to their extracted values; {@code null} if validation fails.
     */
    private Map<String, String> getParametersMap(String url, Consumer<String> errorConsumer) {
        Map<String, String> paramValues = new HashMap<>();

        Matcher matcher = pattern.matcher(url);
        if (!matcher.find()) {
            return Map.of();
        }

        // Iterate ignoring the group of the query string
        for (int i = 0; i < matcher.groupCount() - 1; i++) {
            String parameterValue = matcher.group(i + 1);
            if (!uriParameterValidators.get(i).validate(errorConsumer, parameterValue)) {
                return null;
            }
            paramValues.put(paramNames.get(i), matcher.group(i + 1));
        }

        return paramValues;
    }

    /**
     * Parses the request URI and query parameters, validates them, and invokes the callback
     * with a parsed route pattern if successful.
     *
     * @param url           the concrete request URI.
     * @param req           the HTTP servlet request containing query parameters.
     * @param onSuccess     the callback to invoke with the parsed parameters on success.
     * @param errorConsumer a consumer to handle error messages on validation failure.
     */
    public <E extends Throwable> void checkedParse(String url,
                                            HttpServletRequest req,
                                            CheckedConsumer<ParsedRoutePattern, E> onSuccess,
                                            Consumer<String> errorConsumer) throws E {
        for (QueryParameterValidator validator : queryParameterValidators) {
            if (!validator.validate(errorConsumer, req.getParameter(validator.getName()))) {
                return;
            }
        }

        Map<String, String> paramValues = getParametersMap(url, errorConsumer);
        if (paramValues == null) {
            return;
        }
        onSuccess.accept(new ParsedRoutePattern(paramValues, req));
    }

    /**
     * Parses the request URI and query parameters, validates them, and invokes the callback
     * with a parsed route pattern if successful.
     *
     * @param url           the concrete request URI.
     * @param req           the HTTP servlet request containing query parameters.
     * @param onSuccess     the callback to invoke with the parsed parameters on success.
     * @param errorConsumer a consumer to handle error messages on validation failure.
     */
    public void parse(String url,
                      HttpServletRequest req,
                      Consumer<ParsedRoutePattern> onSuccess,
                      Consumer<String> errorConsumer) {
        for (QueryParameterValidator validator : queryParameterValidators) {
            if (!validator.validate(errorConsumer, req.getParameter(validator.getName()))) {
                return;
            }
        }

        Map<String, String> paramValues = getParametersMap(url, errorConsumer);
        if (paramValues == null) {
            return;
        }
        onSuccess.accept(new ParsedRoutePattern(paramValues, req));
    }
}
