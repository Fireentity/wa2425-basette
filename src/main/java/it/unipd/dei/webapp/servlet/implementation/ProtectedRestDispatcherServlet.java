package it.unipd.dei.webapp.servlet.implementation;

import it.unipd.dei.webapp.config.BoardMapConfig;
import it.unipd.dei.webapp.resource.entities.Message;
import it.unipd.dei.webapp.rest.resources.ResourceRoute;
import it.unipd.dei.webapp.rest.resources.ResourceRouter;
import it.unipd.dei.webapp.rest.resources.implementation.*;
import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import it.unipd.dei.webapp.servlet.LogContext;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.SQLException;

public final class ProtectedRestDispatcherServlet extends AbstractDatabaseServlet {
    private final ResourceRouter router = new ResourceRouter(
            LOGGER,
            new ResourceRoute("board", "GET", this::processBoard),
            new ResourceRoute("replay", "GET", this::processReplay),
            new ResourceRoute("move", "POST", this::processMove),
            new ResourceRoute("undo", "POST", this::processUndo),
            new ResourceRoute("start", "POST", this::processStartMatch)
    );

    private BoardMapConfig boardConfig;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        try {
            this.boardConfig = loadConfig(BoardMapConfig::fromJSON, "boards.json");
        } catch (IOException e) {
            throw new ServletException("Unable to load config file",e);
        }
    }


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

    public BoardMapConfig getBoardConfig() {
        return boardConfig;
    }

    public void processBoard(HttpServletRequest req,
                             HttpServletResponse res,
                             String resourceURI) throws SQLException, IOException {
        new GetBoardByMatchIdRR(req, res, getConnection()).serve();
    }

    public void processReplay(HttpServletRequest req,
                             HttpServletResponse res,
                             String resourceURI) throws SQLException, IOException {
        new ReplayRR(req, res, getConnection()).serve();
    }

    public void processMove(HttpServletRequest req,
                            HttpServletResponse res,
                            String resourceURI) throws SQLException, IOException {
        new MoveTileRR(req, res, getConnection()).serve();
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

    public void processUndo(HttpServletRequest req,
                                HttpServletResponse res,
                                String resourceURI) throws SQLException, IOException {
        new UndoRR(req, res, getConnection()).serve();
    }

    public void processStartMatch(HttpServletRequest req,
                                  HttpServletResponse res,
                                  String resourceURI) throws SQLException, IOException {
        new StartMatchRR(req, res, getConnection(), getTableProvider(), getBoardConfig()).serve();
    }
}
