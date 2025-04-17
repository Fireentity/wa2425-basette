package it.unipd.dei.webapp.rest.resources;

import it.unipd.dei.webapp.rest.resources.parameters.QueryParameterValidator;
import it.unipd.dei.webapp.rest.resources.parameters.UriParameterValidator;
import it.unipd.dei.webapp.rest.resources.parameters.query.IntQueryParameter;
import it.unipd.dei.webapp.rest.resources.parameters.query.RangeIntQueryParameter;
import it.unipd.dei.webapp.rest.resources.parameters.query.StringQueryParameter;
import it.unipd.dei.webapp.rest.resources.parameters.uri.IntUriParameter;

import java.util.ArrayList;
import java.util.List;

/**
 * Builder class for constructing {@link RoutePattern} instances in a readable way.
 * <p>
 * This class is used to define complex URI and query parameter rules for REST endpoints
 * by chaining method calls to add components like fixed path segments, URI parameters, and
 * query parameters with associated validators.
 * </p>
 */
public class RoutePatternBuilder {

    /**
     * List of validators for dynamic URI path parameters.
     */
    private final List<UriParameterValidator> uriParameterValidators = new ArrayList<>();

    /**
     * List of URI path parameter names (e.g., "matchId", "userId").
     */
    private final List<String> uriParamNames = new ArrayList<>();

    /**
     * List of validators for query parameters (e.g., ?page=1).
     */
    private final List<QueryParameterValidator> queryParameterValidators = new ArrayList<>();

    /**
     * String builder used to construct the final regex for the URI pattern.
     */
    private final StringBuilder uriRegex = new StringBuilder();

    /**
     * Static factory method to initiate the builder.
     *
     * @return a new instance of {@code RoutePatternBuilder}.
     */
    public static RoutePatternBuilder create() {
        return new RoutePatternBuilder();
    }

    /**
     * Adds a non-nullable, required string query parameter to the route.
     *
     * @param paramName the name of the query parameter.
     * @return this builder instance.
     */
    public RoutePatternBuilder queryParamStringNotNull(String paramName) {
        queryParameterValidators.add(new StringQueryParameter(paramName, false, true));
        return this;
    }

    /**
     * Adds a nullable, string query parameter to the route.
     *
     * @param paramName the name of the query parameter.
     * @return this builder instance.
     */
    public RoutePatternBuilder queryParamString(String paramName) {
        queryParameterValidators.add(new StringQueryParameter(paramName, true, false));
        return this;
    }

    /**
     * Adds a non-nullable integer query parameter to the route.
     *
     * @param paramName the name of the query parameter.
     * @return this builder instance.
     */
    public RoutePatternBuilder queryParamIntNotNull(String paramName) {
        queryParameterValidators.add(new IntQueryParameter(paramName, false));
        return this;
    }

    /**
     * Adds a non-nullable integer query parameter with a bounded range to the route.
     *
     * @param paramName the name of the query parameter.
     * @param max       the maximum allowed value.
     * @param min       the minimum allowed value.
     * @return this builder instance.
     */
    public RoutePatternBuilder queryParamIntNotNull(String paramName, int max, int min) {
        queryParameterValidators.add(new RangeIntQueryParameter(paramName, false, max, min));
        return this;
    }

    /**
     * Appends a fixed path segment to the URI pattern (e.g., "/match").
     *
     * @param fixedPart the fixed segment of the URI.
     * @return this builder instance.
     */
    public RoutePatternBuilder fixed(String fixedPart) {
        uriRegex.append("/").append(fixedPart);
        return this;
    }

    /**
     * Adds a dynamic integer URI parameter (e.g., "/{userId}") to the route.
     *
     * @param paramName the name of the URI parameter.
     * @return this builder instance.
     */
    public RoutePatternBuilder uriParamInt(String paramName) {
        uriParameterValidators.add(new IntUriParameter());
        uriRegex.append("/").append("(\\w+)");
        uriParamNames.add(paramName);
        return this;
    }

    /**
     * Adds a dynamic string URI parameter (e.g., "/{name}") to the route.
     *
     * @param paramName the name of the URI parameter.
     * @return this builder instance.
     */
    public RoutePatternBuilder uriParamString(String paramName) {
        uriParameterValidators.add(new IntUriParameter());
        uriRegex.append("/").append("(\\w+)");
        uriParamNames.add(paramName);
        return this;
    }

    /**
     * Builds the {@link RoutePattern} instance with the defined URI and query parameters.
     *
     * @return a new {@code RoutePattern} object.
     */
    public RoutePattern build() {
        return new RoutePattern(this.uriParameterValidators,
                queryParameterValidators,
                uriParamNames,
                uriRegex.append("(\\?.*)?$").toString());
    }
}
