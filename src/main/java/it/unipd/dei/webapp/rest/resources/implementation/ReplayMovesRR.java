package it.unipd.dei.webapp.rest.resources.implementation;

import it.unipd.dei.webapp.dao.implementation.ReplayDAO;
import it.unipd.dei.webapp.resource.entities.Actions;
import it.unipd.dei.webapp.resource.entities.Move;
import it.unipd.dei.webapp.resource.entities.ResourceList;
import it.unipd.dei.webapp.rest.resources.AbstractRR;
import it.unipd.dei.webapp.rest.resources.ParsedRoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePatternBuilder;
import it.unipd.dei.webapp.util.ResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Handles the REST endpoint for retrieving the replay of a completed Klotski match.
 * <p>
 * This resource responds to a GET request at:
 * <code>/protected/match/{matchId}/replay</code>
 * </p>
 * <p>
 * It retrieves a list of {@link Move} objects corresponding to the sequence of moves
 * made during the specified match, and returns them as a JSON array.
 * </p>
 */
public final class ReplayMovesRR extends AbstractRR {

    /**
     * The route pattern this resource matches.
     */
    public static final RoutePattern URL_PATTERN = RoutePatternBuilder.create()
            .fixed("protected")
            .fixed("match")
            .uriParamInt("matchId")
            .fixed("replay")
            .build();

    /**
     * Constructs a new {@code ReplayRR} to serve the replay data of a match.
     *
     * @param req the HTTP request object, which should include the match ID in the URI.
     * @param res the HTTP response object for sending data or errors back to the client.
     * @param con the connection to the database used to retrieve the replay information.
     */
    public ReplayMovesRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super(Actions.REPLAY_MOVES, req, res, con);
    }

    /**
     * Processes the HTTP GET request to fetch the move history for a given match.
     * <ul>
     *     <li>Parses the match ID from the request URI.</li>
     *     <li>Uses {@link ReplayDAO} to fetch the list of moves for that match.</li>
     *     <li>If found, serializes and returns the moves as a JSON array.</li>
     *     <li>If not found, returns a 404 error.</li>
     * </ul>
     *
     * @throws IOException if an error occurs while writing the JSON response.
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
        ResponseUtil.sendBadRequest("Wrong uri format", "ERM05", message, LOGGER, res);
    }

    private void process(ParsedRoutePattern uri) throws IOException {
        try {

            int matchId = uri.getIntUriParam("matchId");

            // Use ReplayDAO to retrieve the replay data (both board and moves).
            List<Move> moves = new ReplayDAO(con, matchId).access().getOutputParam();
            if (moves == null) {
                ResponseUtil.sendResourceNotFound("Resource not found",
                        "ERM10",
                        "No match found for id %d ".formatted(matchId),
                        LOGGER,
                        res);
                return;
            }

            try (OutputStream out = res.getOutputStream()) {
                new ResourceList<>(moves).toJSON(out);
                res.setStatus(HttpServletResponse.SC_OK);
            }
        } catch (SQLException e) {
            ResponseUtil.sendInternalServerError(
                    "Unable to execute action %s".formatted(Actions.REPLAY_MOVES),
                    "ERM15",
                    "Database error while executing request, please contact the system administrator to report this error.",
                    e,
                    LOGGER,
                    res);
        }
    }
}
