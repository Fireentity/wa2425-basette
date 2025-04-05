package it.unipd.dei.webapp.rest.resources;

import it.unipd.dei.webapp.util.CheckedConsumer;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public record ResourceRoute(
        String resourceName,
        String allowedMethod,
        CheckedConsumer resourceRunnable
) {

    public void dispatch(final HttpServletRequest req,
                         final HttpServletResponse res,
                         String resourceSpecificURI) throws Exception {
        resourceRunnable.run(req, res, resourceSpecificURI);
    }
}
