package it.unipd.dei.webapp.rest.resources.implementation;

import com.fasterxml.jackson.core.JsonParseException;
import it.unipd.dei.webapp.dao.implementation.MoveTileDAO;
import it.unipd.dei.webapp.exceptions.MoveTileException;
import it.unipd.dei.webapp.exceptions.TileNotFoundException;
import it.unipd.dei.webapp.resource.entities.Actions;
import it.unipd.dei.webapp.resource.requests.MoveRequest;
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
 * Handles the REST endpoint for moving a tile within an active Klotski match.
 * <p>
 * This resource handles a POST request to the endpoint:
 * <code>/protected/match/{matchId}/tile/{tileId}/move</code>.
 * The request body must include a JSON payload specifying the direction to move the tile.
 * </p>
 * <p>
 * If the move is valid and successful, the tile's new position is applied and HTTP 200 is returned.
 * </p>
 */
public final class MoveTileRR extends AbstractRR {

    /**
     * The URL pattern this resource responds to.
     */
    public static final RoutePattern URL_PATTERN = RoutePatternBuilder.create()
            .fixed("protected")
            .fixed("match")
            .uriParamInt("matchId")
            .fixed("tile")
            .uriParamInt("tileId")
            .fixed("move")
            .build();

    /**
     * Constructs a new {@code MoveTileRR} resource to handle a tile movement request.
     *
     * @param req the HTTP request object containing the match and tile IDs, and the direction.
     * @param res the HTTP response object used to send the result or errors.
     * @param con the database connection used to apply the move through DAO.
     */
    public MoveTileRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super(Actions.MOVE_TILE, req, res, con);
    }

    /**
     * Processes the HTTP POST request to move a tile within a match.
     * <ul>
     *     <li>Extracts the match ID and tile ID from the URL.</li>
     *     <li>Parses the move direction from the request body.</li>
     *     <li>Uses {@link MoveTileDAO} to apply the movement to the database and update the board state.</li>
     *     <li>Logs success and responds with HTTP 200 if the move was successful.</li>
     *     <li>Handles various error conditions (invalid input, DB error, etc.) with appropriate error codes.</li>
     * </ul>
     *
     * @throws IOException if an input/output error occurs during request parsing or response writing.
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
        ResponseUtil.sendBadRequest("Wrong uri format", "ETM05", message, LOGGER, res);
    }

    private void process(ParsedRoutePattern uri) throws IOException {
        try {

            int matchId = uri.getIntUriParam("matchId");
            int tileId = uri.getIntUriParam("tileId");

            MoveRequest moveRequest = MoveRequest.fromJSON(
                    req.getInputStream()
            );

            new MoveTileDAO(con, matchId, tileId, moveRequest.getDirection()).access();

            ResponseUtil.sendSuccess(
                    "Move request successfully executed for match %s and tile %s.".formatted(matchId, tileId),
                    LOGGER,
                    res
            );
        } catch (JsonParseException e) {
            ResponseUtil.sendBadRequest("Wrong request format",
                    "ETM05",
                    e.getOriginalMessage(),
                    LOGGER,
                    res);
        } catch (SQLException e) {
            if(e.getCause() instanceof TileNotFoundException) {
                ResponseUtil.sendConflict("Unable to find requested resource",
                        "ETM10",
                        e.getCause().getMessage(),
                        LOGGER,
                        res);
                return;
            }
            if(e.getCause() instanceof MoveTileException) {
                ResponseUtil.sendConflict("Request generated a conflict",
                        "ETM10",
                        e.getCause().getMessage(),
                        LOGGER,
                        res);
                return;
            }
            ResponseUtil.sendInternalServerError(
                    "Unable to execute action %s".formatted(Actions.MOVE_TILE),
                    "ETM15",
                    "Database error while executing request, please contact the system administrator to report this error.",
                    e,
                    LOGGER,
                    res);
        }
    }
}
