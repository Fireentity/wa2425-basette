package it.unipd.dei.webapp.rest.resources;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Functional interface representing a handler that executes the logic
 * for a specific REST resource route.
 * <p>
 * Implementations of this interface are typically provided as method
 * references or lambdas in the {@link ResourceRoute} configuration.
 * </p>
 *
 * <p>
 * It encapsulates the execution of resource logic using the standard
 * {@link HttpServletRequest} and {@link HttpServletResponse} objects.
 * </p>
 *
 * @see ResourceRoute
 */
@FunctionalInterface
public interface RouteDispatcher {

    /**
     * Executes the resource logic associated with a specific HTTP request.
     *
     * @param req the HTTP request object.
     * @param res the HTTP response object.
     * @throws Exception if any error occurs while processing the request.
     */
    void run(HttpServletRequest req, HttpServletResponse res) throws Exception;
}
