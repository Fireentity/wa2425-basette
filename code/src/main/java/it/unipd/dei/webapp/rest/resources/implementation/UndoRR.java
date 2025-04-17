package it.unipd.dei.webapp.rest.resources.implementation;

import it.unipd.dei.webapp.dao.implementation.UndoDAO;
import it.unipd.dei.webapp.exceptions.MatchAlreadyFinishedException;
import it.unipd.dei.webapp.exceptions.UndoMoveException;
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
 * Handles the REST endpoint for undoing the last move made in a Klotski match.
 * <p>
 * This resource responds to a POST request at:
 * <code>/protected/match/{matchId}/undo</code>
 * </p>
 * <p>
 * If successful, the server applies the inverse of the last recorded move and returns HTTP 200.
 * </p>
 */
public final class UndoRR extends AbstractRR {

    /**
     * The URL pattern this resource responds to.
     */
    public static final RoutePattern URL_PATTERN = RoutePatternBuilder.create()
            .fixed("protected")
            .fixed("match")
            .uriParamInt("matchId")
            .fixed("undo")
            .build();

    /**
     * Constructs a new {@code UndoRR} instance to handle undo requests for a match.
     *
     * @param req the HTTP request, expected to contain the match ID in the URI.
     * @param res the HTTP response used to return success or failure status.
     * @param con the database connection used to perform the undo operation.
     */
    public UndoRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super(Actions.UNDO_MOVE, req, res, con);
    }

    /**
     * Processes the HTTP POST request to undo the last move made in a match.
     * <ul>
     *     <li>Parses the match ID from the URL.</li>
     *     <li>Executes {@link UndoDAO} to revert the latest move in the match.</li>
     *     <li>Returns HTTP 200 if successful, or an appropriate error if something fails.</li>
     * </ul>
     *
     * @throws IOException if writing the error response fails.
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
        ResponseUtil.sendBadRequest("Wrong uri format", "EDU05", message, LOGGER, res);
    }

    private void process(ParsedRoutePattern uri) {
        try {
            int matchId = uri.getIntUriParam("matchId");

            new UndoDAO(con, matchId).access().getOutputParam();

            ResponseUtil.sendSuccess("Undo performed successfully, board restored to a previous state", LOGGER, res);
        } catch (SQLException e) {
            if (e.getCause() instanceof MatchAlreadyFinishedException || e.getCause() instanceof UndoMoveException) {
                ResponseUtil.sendConflict("Request generated a conflict",
                        "EDU10",
                        e.getCause().getMessage(),
                        LOGGER,
                        res);

            }
            ResponseUtil.sendInternalServerError(
                    "Unable to execute action %s".formatted(Actions.START_MATCH),
                    "EDU15",
                    "Database error while executing request, please contact the system administrator to report this error.",
                    e,
                    LOGGER,
                    res);
        }
    }
}
