package it.unipd.dei.webapp.rest.resources;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Represents a single route in the REST API routing system.
 * <p>
 * This record binds a specific {@link RoutePattern} to a corresponding
 * HTTP method and a {@link RouteDispatcher} that executes the logic
 * for handling requests that match the route.
 * </p>
 *
 * @param routePattern    The pattern used to match incoming request URIs.
 * @param allowedMethod   The HTTP method (e.g., GET, POST) allowed for this route.
 * @param resourceRunnable The dispatcher function that handles matched requests.
 */
public record ResourceRoute(
        RoutePattern routePattern,
        String allowedMethod,
        RouteDispatcher resourceRunnable
) {

    public void dispatch(final HttpServletRequest req,
                         final HttpServletResponse res) throws Exception {
        resourceRunnable.run(req, res);
    }
}
