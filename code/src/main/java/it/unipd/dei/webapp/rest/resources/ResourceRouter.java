package it.unipd.dei.webapp.rest.resources;

import it.unipd.dei.webapp.resource.entities.Message;
import it.unipd.dei.webapp.util.ResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.Logger;

import java.io.OutputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static it.unipd.dei.webapp.rest.resources.AbstractRR.JSON_UTF_8_MEDIA_TYPE;
import static it.unipd.dei.webapp.rest.resources.AbstractRR.LOGGER;

/**
 * Dispatches incoming HTTP requests to the appropriate {@link ResourceRoute}
 * based on the request method and URI pattern.
 * <p>
 * This class acts as a simple router in the backend architecture, matching
 * requests against defined route patterns and triggering the correct resource logic.
 * </p>
 *
 * <p>
 * It also handles errors for unknown routes or unsupported methods.
 * </p>
 */
public class ResourceRouter {

    /**
     * Logger used for tracking routing and dispatch behavior.
     */
    private final Logger logger;

    /**
     * The list of all registered routes managed by this router.
     */
    private final List<ResourceRoute> routes;

    /**
     * Creates a new {@code ResourceRouter} with the specified logger and a list of routes.
     *
     * @param logger the logger instance used to log routing actions and warnings.
     * @param route  the set of route definitions to register with the router.
     */
    public ResourceRouter(Logger logger, ResourceRoute... route) {
        this.logger = logger;
        routes = Arrays.asList(route);
    }

    /**
     * Dispatches an HTTP request to the matching route handler.
     * <p>
     * The method performs the following steps:
     * <ul>
     *     <li>Checks if any route pattern matches the incoming URI.</li>
     *     <li>Checks if the HTTP method is supported for that route.</li>
     *     <li>Delegates execution to the matching route's {@link RouteDispatcher}.</li>
     *     <li>Sends a 404 or 405 error if no match or method mismatch occurs.</li>
     * </ul>
     *
     * @param req  the HTTP request to be dispatched.
     * @param res  the HTTP response used to write the result or error.
     * @param out  the output stream for writing error messages directly.
     * @throws Exception if any exception occurs during dispatch execution.
     */
    public void dispatch(HttpServletRequest req, HttpServletResponse res, OutputStream out) throws Exception {
        String method = req.getMethod();
        String path = req.getRequestURI();
        Optional<ResourceRoute> routeOptional = routes.stream()
                .filter(r -> r.routePattern().matches(path))
                .findFirst();

        if (routeOptional.isEmpty()) {
            logger.warn("Unknown resource requested: {}.", req.getRequestURI());
            res.setStatus(HttpServletResponse.SC_NOT_FOUND);
            res.setContentType(JSON_UTF_8_MEDIA_TYPE);
            new Message("Unknown resource requested.", "E4A6",
                    String.format("Requested resource is %s.", req.getRequestURI())).toJSON(out);
            return;
        }

        ResourceRoute route = routeOptional.get();
        if (!route.allowedMethod().equals(method)) {
            ResponseUtil.sendMethodNotAllowed("Method not allowed",
                    "ES84",
                    "Method not found for resource %s".formatted(route.allowedMethod()),
                    LOGGER,
                    res);
            return;
        }

        route.dispatch(req, res);
    }

}
