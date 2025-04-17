package it.unipd.dei.webapp.rest.resources.implementation;

import it.unipd.dei.webapp.dao.implementation.ResetDAO;
import it.unipd.dei.webapp.exceptions.MatchAlreadyFinishedException;
import it.unipd.dei.webapp.resource.entities.Actions;
import it.unipd.dei.webapp.rest.resources.AbstractRR;
import it.unipd.dei.webapp.rest.resources.ParsedRoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePatternBuilder;
import it.unipd.dei.webapp.util.ResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Handles the REST endpoint for resetting a Klotski match board.
 * <p>
 * This resource responds to a POST request at the following endpoint:
 * <code>/protected/match/{matchId}/reset</code>.
 * </p>
 * <p>
 * It resets the current board state of the specified match and returns the initial configuration.
 * </p>
 */
public final class ResetRR extends AbstractRR {

    /**
     * The route pattern this resource matches.
     */
    public static final RoutePattern URL_PATTERN = RoutePatternBuilder.create()
            .fixed("protected")
            .fixed("match")
            .uriParamInt("matchId")
            .fixed("reset")
            .build();

    /**
     * Constructs a new {@code ResetRR} to process a board reset request.
     *
     * @param req the HTTP request object containing the match ID in the URL.
     * @param res the HTTP response object used to return the result or error message.
     * @param con the database connection used to reset the match board via DAO.
     */
    public ResetRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super(Actions.RESET_MATCH, req, res, con);
    }

    /**
     * Processes the HTTP request to reset the board of a specific match.
     * <ul>
     *     <li>Parses the match ID from the request URI.</li>
     *     <li>Invokes {@link ResetDAO} to reset the board state to its initial configuration.</li>
     *     <li>If successful, returns the new board state as JSON with HTTP 200.</li>
     *     <li>If the board is not found, returns HTTP 404 with an error message.</li>
     *     <li>Handles database or unexpected errors gracefully with appropriate error responses.</li>
     * </ul>
     *
     * @throws IOException if an I/O error occurs while writing the response.
     */
    @Override
    protected void doServe() throws IOException {
        URL_PATTERN.checkedParse(
                req.getRequestURI(),
                req,
                this::process,
                this::onError
        );
    }

    private void onError(String message) {
        ResponseUtil.sendBadRequest("Wrong uri format", "EMR05", message, LOGGER, res);
    }


    private void process(ParsedRoutePattern uri) {
        try {
            // Parse the matchId from the request URI.
            int matchId = uri.getIntUriParam("matchId");

            // Use ResetDAO to reset the board for the specified match.
            new ResetDAO(con, matchId).access().getOutputParam();

            ResponseUtil.sendSuccess("Match %d successfully reset".formatted(matchId), LOGGER, res);
        } catch (SQLException e) {
            if(e.getCause() instanceof MatchAlreadyFinishedException) {
                ResponseUtil.sendConflict("The match is already finished",
                        "EMR15",
                        e.getCause().getMessage(),
                        LOGGER,
                        res);
                return;
            }
            ResponseUtil.sendInternalServerError(
                    "Unable to execute action %s".formatted(Actions.RESET_MATCH),
                    "EMR20",
                    "Database error while executing request, please contact the system administrator to report this error.",
                    e,
                    LOGGER,
                    res);
        }
    }
}
