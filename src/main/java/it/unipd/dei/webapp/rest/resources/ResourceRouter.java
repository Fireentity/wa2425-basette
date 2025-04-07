package it.unipd.dei.webapp.rest.resources;

import it.unipd.dei.webapp.resource.entities.Message;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.Logger;

import java.io.OutputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static it.unipd.dei.webapp.rest.resources.AbstractRR.JSON_UTF_8_MEDIA_TYPE;

public class ResourceRouter {
    private final Logger logger;
    private final List<ResourceRoute> routes;

    public ResourceRouter(Logger logger, ResourceRoute... route) {
        this.logger = logger;
        routes = Arrays.asList(route);
    }

    public void dispatch(HttpServletRequest req, HttpServletResponse res, OutputStream out) throws Exception {
        String method = req.getMethod();
        String path = req.getRequestURI();
        Optional<ResourceRoute> routeOptional = routes.stream()
                .filter(r -> path.lastIndexOf(r.resourceName()) > 0)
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
        String requestSpecificURI = requestSpecificURI(path, route);
        if (requestSpecificURI.isEmpty() && method.equals("GET")) {
            logger.warn("Invalid request URI for board resource: {}.", path);
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            new Message("Invalid request URI for board resource.", "E4A5",
                    "The request must include a valid match ID.").toJSON(out);
            return;
        }

        if (!route.allowedMethod().equals(method)) {
            logger.warn("Unsupported operation for URI /rest/board/{id}: {}.", method);
            res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            new Message("Unsupported operation for URI /board.", "E4A5",
                    String.format("Requested operation %s.", method)).toJSON(out);
            return;
        }

        route.dispatch(req, res, requestSpecificURI(path, route));
    }

    private String requestSpecificURI(String path, ResourceRoute route) {
        String resourceName = route.resourceName();
        return path.substring(path.lastIndexOf(resourceName) + resourceName.length());
    }


}
