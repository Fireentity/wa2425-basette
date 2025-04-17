package it.unipd.dei.webapp.rest.resources.implementation;

import it.unipd.dei.webapp.dao.implementation.GetTilesDAO;
import it.unipd.dei.webapp.resource.entities.Actions;
import it.unipd.dei.webapp.resource.entities.ResourceList;
import it.unipd.dei.webapp.resource.entities.Tile;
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
 * Handles the REST endpoint for retrieving the list of tiles associated with a specific match.
 * <p>
 * This resource is mapped to the GET request on the endpoint:
 * <code>/protected/board/{boardId}/tile</code>.
 * </p>
 * <p>
 * On success, the response contains a JSON array of tile objects representing the current game state.
 * </p>
 */
public class GetTilesRR extends AbstractRR {
    /**
     * The route pattern that this resource handles.
     */
    public static final RoutePattern URL_PATTERN = RoutePatternBuilder.create()
            .fixed("protected")
            .fixed("board")
            .uriParamInt("boardId")
            .fixed("tile")
            .build();
    /**
     * Constructs a new {@code GetTilesRR} to handle a tile retrieval request.
     *
     * @param req the HTTP request object containing the match ID in the URI.
     * @param res the HTTP response object for sending data or error responses.
     * @param con the connection to the database, used for executing the tile query.
     */
    public GetTilesRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super(Actions.GET_TILES, req, res, con);
    }

    /**
     * Processes the request to retrieve the tiles associated with the given match ID.
     * <ul>
     *     <li>Parses the match ID from the URL.</li>
     *     <li>Uses {@link GetTilesDAO} to fetch the tiles from the database.</li>
     *     <li>Returns the result in JSON format (implicit via DAO and output stream).</li>
     * </ul>
     * <p>
     * If an error occurs during data retrieval, an appropriate JSON-formatted error response is returned.
     * </p>
     *
     * @throws IOException if an error occurs while writing the response.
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
        ResponseUtil.sendBadRequest("Wrong uri format", "EBT05", message, LOGGER, res);
    }

    private void process(ParsedRoutePattern uri) throws IOException {
        try (OutputStream out = res.getOutputStream()) {
            int boardId = uri.getIntUriParam("boardId");
            List<Tile> tiles = new GetTilesDAO(con, boardId).access().getOutputParam();
            if(tiles == null) {
                ResponseUtil.sendResourceNotFound("Resource not found",
                        "EBT10",
                        "No tiles found for board id %d ".formatted(boardId),
                        LOGGER,
                        res);
                return;
            }
            new ResourceList<>(tiles).toJSON(out);
            res.setStatus(HttpServletResponse.SC_OK);
        } catch (SQLException e) {
            ResponseUtil.sendInternalServerError(
                    "Unable to execute action %s".formatted(Actions.GET_TILES),
                    "EBT15",
                    "Database error while executing request, please contact the system administrator to report this error.",
                    e,
                    LOGGER,
                    res);
        }
    }
}
