package it.unipd.dei.webapp.rest;

import it.unipd.dei.webapp.dao.StartGameDAO;
import it.unipd.dei.webapp.resource.entities.Actions;
import it.unipd.dei.webapp.resource.entities.Message;
import it.unipd.dei.webapp.resource.entities.Tile;
import it.unipd.dei.webapp.resource.entities.User;
import it.unipd.dei.webapp.util.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * A REST resource for starting a new game.
 *
 * <p>
 * This resource expects a GET request with a URL parameter specifying the starting configuration
 * as an integer. For example:
 * <pre>
 *    /startGame?configuration=1
 * </pre>
 * Allowed values are: 1, 2, 3.
 * </p>
 *
 * <p>
 * On success, a new match record is inserted into the database along with the board and its tiles.
 * A success message including the new match identifier is returned.
 * </p>
 */
public final class StartGameRR extends AbstractRR {

    /**
     * Creates a new REST resource for starting a new game.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public StartGameRR(final HttpServletRequest req, final HttpServletResponse res, Connection con) {
        super(Actions.START_GAME, req, res, con);
    }

    @Override
    protected void doServe() throws IOException {
        Message m = null;
        // Retrieve the starting configuration from the request parameters as an integer.
        String configParam = req.getParameter("configuration");
        if (configParam == null || configParam.isBlank()) {
            LOGGER.warn("Starting configuration not provided in request parameters.");
            m = new Message(ErrorCode.WRONG_FORMAT.getErrorMessage(),
                    String.valueOf(ErrorCode.WRONG_FORMAT.getErrorCode()),
                    "Missing starting configuration parameter.");
            res.setStatus(ErrorCode.WRONG_FORMAT.getHTTPCode());
            m.toJSON(res.getOutputStream());
            return;
        }

        int startConfigId;
        try {
            startConfigId = Integer.parseInt(configParam);
        } catch (NumberFormatException e) {
            LOGGER.warn("Invalid starting configuration format. Must be an integer.");
            m = new Message(ErrorCode.WRONG_FORMAT.getErrorMessage(),
                    String.valueOf(ErrorCode.WRONG_FORMAT.getErrorCode()),
                    "Starting configuration parameter must be an integer.");
            res.setStatus(ErrorCode.WRONG_FORMAT.getHTTPCode());
            m.toJSON(res.getOutputStream());
            return;
        }

        // Retrieve the current user from the session.
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            LOGGER.warn("User not found in session.");
            m = new Message(ErrorCode.USER_NOT_FOUND.getErrorMessage(),
                    String.valueOf(ErrorCode.USER_NOT_FOUND.getErrorCode()),
                    "User not logged in.");
            res.setStatus(ErrorCode.USER_NOT_FOUND.getHTTPCode());
            m.toJSON(res.getOutputStream());
            return;
        }

        try {
            // Create board configuration based on the start configuration id.
            List<Tile> tiles = getStartingBoardConfiguration(startConfigId);
            // Insert a new match record, its board, and the board tiles using StartGameDAO.
            int matchId = new StartGameDAO(con, startConfigId, user.id(), tiles)
                    .access().getOutputParam();

            // Return a success message including the new match id.
            m = new Message("Game started successfully. Match ID: " + matchId);
            res.setStatus(HttpServletResponse.SC_OK);
            m.toJSON(res.getOutputStream());
        } catch (SQLException e) {
            LOGGER.error("Database error while starting a new game.", e);
            m = new Message("Database error while starting a new game.", "E5A1", e.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        } catch (IOException e) {
            LOGGER.error("I/O error while processing start game request.", e);
            m = new Message("I/O error while processing start game request.", "E5A1", e.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }

    /**
     * Returns a list of board tiles representing the starting configuration.
     *
     * <p>
     * This method creates a list of {@link Tile} objects based on the chosen configuration id.
     * The boardMatchId is set to 0 (a dummy value) since the actual match id will be assigned
     * in the DAO.
     * </p>
     *
     * @param configId the chosen configuration id (e.g., 1, 2, or 3).
     * @return a list of {@link Tile} objects representing the starting board.
     */
    private List<Tile> getStartingBoardConfiguration(int configId) {
        List<Tile> boardTiles = new ArrayList<>();
        switch (configId) {
            case 1:
                // Example configuration for configuration 1.
                boardTiles.add(new Tile(null, 1, 1, 0, 0, false, 0));
                boardTiles.add(new Tile(null, 1, 1, 1, 0, false, 0));
                boardTiles.add(new Tile(null, 1, 1, 2, 0, true, 0));
                break;
            case 2:
                boardTiles.add(new Tile(null, 2, 1, 0, 0, false, 0));
                boardTiles.add(new Tile(null, 1, 2, 2, 0, false, 0));
                break;
            case 3:
                boardTiles.add(new Tile(null, 1, 2, 0, 0, false, 0));
                boardTiles.add(new Tile(null, 2, 2, 1, 1, false, 0));
                break;
            default:
                // Default configuration (configuration 1).
                boardTiles.add(new Tile(null, 1, 1, 0, 0, false, 0));
                boardTiles.add(new Tile(null, 1, 1, 1, 0, false, 0));
                boardTiles.add(new Tile(null, 1, 1, 2, 0, true, 0));
                break;
        }
        return boardTiles;
    }
}
