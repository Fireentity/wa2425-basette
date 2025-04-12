package it.unipd.dei.webapp.servlet.implementation;

import it.unipd.dei.webapp.resource.entities.Message;
import it.unipd.dei.webapp.rest.resources.ResourceRoute;
import it.unipd.dei.webapp.rest.resources.ResourceRouter;
import it.unipd.dei.webapp.rest.resources.implementation.LoginRR;
import it.unipd.dei.webapp.rest.resources.implementation.RegisterRR;
import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import it.unipd.dei.webapp.servlet.LogContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.SQLException;

public final class RestDispatcherServlet extends AbstractDatabaseServlet {
    private final ResourceRouter router = new ResourceRouter(
            LOGGER,
            new ResourceRoute("login", "POST", this::processLogin),
            new ResourceRoute("register", "POST", this::processRegister)
    );

    @Override
    protected void service(final HttpServletRequest req, final HttpServletResponse res) throws IOException {
        LogContext.setIPAddress(req.getRemoteAddr());

        try (OutputStream out = res.getOutputStream()) {
            try {
                router.dispatch(req, res, out);
            } catch (Throwable t) {
                LOGGER.error("Unexpected error while processing the REST resource.", t);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                new Message("Unexpected error.", "E5A1", t.getMessage()).toJSON(out);
            }
        } finally {
            LogContext.removeIPAddress();

        }
    }

    public void processLogin(HttpServletRequest req,
                             HttpServletResponse res,
                             String resourceURI) throws SQLException, IOException {
        new LoginRR(req, res, getConnection(), getTableProvider()).serve();
    }

    public void processRegister(HttpServletRequest req,
                             HttpServletResponse res,
                             String resourceURI) throws SQLException, IOException {
        new RegisterRR(req, res, getConnection()).serve();
    }
}
