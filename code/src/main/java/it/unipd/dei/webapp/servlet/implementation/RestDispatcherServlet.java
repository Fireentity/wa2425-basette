package it.unipd.dei.webapp.servlet.implementation;

import it.unipd.dei.webapp.resource.config.BoardMapConfig;
import it.unipd.dei.webapp.resource.entities.Message;
import it.unipd.dei.webapp.rest.resources.ResourceRoute;
import it.unipd.dei.webapp.rest.resources.ResourceRouter;
import it.unipd.dei.webapp.rest.resources.implementation.*;
import it.unipd.dei.webapp.servlet.AbstractConfigDatabaseServlet;
import it.unipd.dei.webapp.servlet.LogContext;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.SQLException;

/**
 * Central servlet responsible for dispatching incoming REST requests
 * to their appropriate handlers using a {@link ResourceRouter}.
 * <p>
 * This servlet initializes configuration, maps URL patterns to
 * REST resource handlers, and manages request lifecycles and error handling.
 * </p>
 */
public final class RestDispatcherServlet extends AbstractConfigDatabaseServlet {

    /**
     * Router that maps HTTP request methods and URI patterns
     * to corresponding resource-processing methods.
     */
    private final ResourceRouter router = new ResourceRouter(
            LOGGER,
            new ResourceRoute(GetBoardRR.URL_PATTERN, "GET", this::processBoard),
            new ResourceRoute(GetBoardConfigurationsRR.URL_PATTERN, "GET", this::processConfig),
            new ResourceRoute(GetTilesRR.URL_PATTERN, "GET", this::processTiles),
            new ResourceRoute(GetMatchesRR.URL_PATTERN, "GET", this::processMatches),
            new ResourceRoute(ResetRR.URL_PATTERN, "POST", this::processReset),
            new ResourceRoute(ReplayMovesRR.URL_PATTERN, "GET", this::processReplay),
            new ResourceRoute(MoveTileRR.URL_PATTERN, "POST", this::processMove),
            new ResourceRoute(UndoRR.URL_PATTERN, "POST", this::processUndo),
            new ResourceRoute(StartMatchRR.URL_PATTERN, "POST", this::processStartMatch),
            new ResourceRoute(LoginRR.URL_PATTERN, "POST", this::processLogin),
            new ResourceRoute(RegisterRR.URL_PATTERN, "POST", this::processRegister),
            new ResourceRoute(GetMatchRR.URL_PATTERN, "GET", this::processMatch)
    );

    /**
     * Holds the mapping of board configurations loaded from a JSON config file.
     */
    private BoardMapConfig boardConfig;

    /**
     * Initializes the servlet and loads board configuration from a file.
     *
     * @param config the servlet configuration provided by the container.
     * @throws ServletException if an error occurs while loading the configuration file.
     */
    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        try {
            this.boardConfig = loadConfig(BoardMapConfig::fromJSON, "boards.json");
        } catch (IOException e) {
            throw new ServletException("Unable to load config file",e);
        }
    }

    /**
     * Handles all incoming HTTP requests and delegates them to the proper REST resource
     * using the configuration provided earlier in {@code router}.
     *
     * @param req the HTTP request object.
     * @param res the HTTP response object.
     * @throws IOException if an I/O error occurs during request handling.
     */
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

    /**
     * Returns the loaded board configuration map.
     *
     * @return the board configuration object.
     */
    public BoardMapConfig getBoardConfig() {
        return boardConfig;
    }

    /**
     * Processes a GET request to retrieve the board of a match.
     *
     * @param req the HTTP request object containing match ID in the URI.
     * @param res the HTTP response object for sending the board data.
     * @throws SQLException if a database access error occurs.
     * @throws IOException  if an I/O error occurs during request processing.
     */
    public void processConfig(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        new GetBoardConfigurationsRR(req, res, getConnection(),boardConfig).serve();
    }

    public void processBoard(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        new GetBoardRR(req, res, getConnection()).serve();
    }

    /**
     * Processes a GET request to retrieve a list of matches for a user.
     *
     * @param req the HTTP request object containing user ID and query parameters.
     * @param res the HTTP response object for sending the match data.
     * @throws SQLException if a database access error occurs.
     * @throws IOException  if an I/O error occurs during request processing.
     */
    public void processMatch(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        new GetMatchRR(req, res, getConnection()).serve();
    }

    /**
     * Processes a GET request to retrieve a list of matches for a user.
     *
     * @param req the HTTP request object containing user ID and query parameters.
     * @param res the HTTP response object for sending the match data.
     * @throws SQLException if a database access error occurs.
     * @throws IOException  if an I/O error occurs during request processing.
     */
    public void processMatches(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        new GetMatchesRR(req, res, getConnection()).serve();
    }

    /**
     * Processes a GET request to retrieve the tiles of a match.
     *
     * @param req the HTTP request object containing match ID.
     * @param res the HTTP response object for sending tile data.
     * @throws SQLException if a database access error occurs.
     * @throws IOException  if an I/O error occurs during request processing.
     */
    public void processTiles(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        new GetTilesRR(req, res, getConnection()).serve();
    }

    /**
     * Processes a GET request to retrieve the move history of a match (replay).
     *
     * @param req the HTTP request object containing match ID.
     * @param res the HTTP response object for sending the move history.
     * @throws SQLException if a database access error occurs.
     * @throws IOException  if an I/O error occurs during request processing.
     */
    public void processReplay(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        new ReplayMovesRR(req, res, getConnection()).serve();
    }

    /**
     * Processes a POST request to move a tile in a match.
     *
     * @param req the HTTP request object containing match and tile IDs, and movement direction.
     * @param res the HTTP response object for sending success or error messages.
     * @throws SQLException if a database access error occurs.
     * @throws IOException  if an I/O error occurs during request processing.
     */
    public void processMove(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        new MoveTileRR(req, res, getConnection()).serve();
    }

    /**
     * Processes a POST request to undo the last move in a match.
     *
     * @param req the HTTP request object containing match ID.
     * @param res the HTTP response object for sending the updated board or error message.
     * @throws SQLException if a database access error occurs.
     * @throws IOException  if an I/O error occurs during request processing.
     */
    public void processUndo(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        new UndoRR(req, res, getConnection()).serve();
    }

    /**
     * Processes a POST request to start a new Klotski match.
     *
     * @param req the HTTP request object containing match configuration details.
     * @param res the HTTP response object for sending match creation status.
     * @throws SQLException if a database access error occurs.
     * @throws IOException  if an I/O error occurs during request processing.
     */
    public void processStartMatch(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        new StartMatchRR(req, res, getConnection(), getBoardConfig()).serve();
    }

    /**
     * Processes a POST request to log in a user.
     *
     * @param req the HTTP request object containing login credentials.
     * @param res the HTTP response object for sending authentication status.
     * @throws SQLException if a database access error occurs.
     * @throws IOException  if an I/O error occurs during request processing.
     */
    public void processLogin(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        new LoginRR(req, res, getConnection()).serve();
    }

    /**
     * Processes a POST request to register a new user.
     *
     * @param req the HTTP request object containing user registration data.
     * @param res the HTTP response object for sending registration status.
     * @throws SQLException if a database access error occurs.
     * @throws IOException  if an I/O error occurs during request processing.
     */
    public void processRegister(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        new RegisterRR(req, res, getConnection()).serve();
    }

    /**
     * Processes a POST request to reset the board of a match to its initial configuration.
     *
     * @param req the HTTP request object containing match ID.
     * @param res the HTTP response object for sending the reset confirmation or error.
     * @throws SQLException if a database access error occurs.
     * @throws IOException  if an I/O error occurs during request processing.
     */
    public void processReset(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        new ResetRR(req, res, getConnection()).serve();
    }
}
