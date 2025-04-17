package it.unipd.dei.webapp.rest.resources.implementation;

import it.unipd.dei.webapp.dao.implementation.GetBoardDAO;
import it.unipd.dei.webapp.resource.entities.Actions;
import it.unipd.dei.webapp.resource.entities.Board;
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

/**
 * Handles the REST API endpoint for retrieving the current {@link Board}
 * of a specific match.
 * <p>
 * The endpoint this resource responds to is:
 * <pre>
 *     GET /protected/board/{boardId}
 * </pre>
 * This class:
 * <ul>
 *     <li>Parses the match ID from the URL</li>
 *     <li>Calls {@link GetBoardDAO} to retrieve the board from the database</li>
 *     <li>Serializes the result to JSON and sends the HTTP response</li>
 * </ul>
 */
public final class GetBoardRR extends AbstractRR {

    /**
     * The route pattern that this resource handles.
     */
    public static final RoutePattern URL_PATTERN = RoutePatternBuilder.create()
            .fixed("protected")
            .fixed("board")
            .uriParamString("boardId")
            .build();

    /**
     * Creates a new {@code GetBoardRR} REST resource.
     *
     * @param req the HTTP request object.
     * @param res the HTTP response object.
     * @param con the connection to the database.
     */
    public GetBoardRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super(Actions.GET_BOARD, req, res, con);
    }

    /**
     * Executes the REST operation to retrieve the board for the specified match.
     * <ul>
     *     <li>Parses the match ID from the URI</li>
     *     <li>Uses {@link GetBoardDAO} to fetch the board entity</li>
     *     <li>If found, returns it as a JSON response with HTTP 200</li>
     *     <li>If not found, responds with HTTP 404 and an error message</li>
     * </ul>
     *
     * @throws IOException if an I/O error occurs during response writing.
     */
    @Override
    protected void doServe() throws IOException {
        URL_PATTERN.checkedParse(req.getRequestURI(),
                req,
                this::process,
                this::onError
        );
    }

    private void onError(String message) {
        ResponseUtil.sendBadRequest("Wrong uri format", "EBI05", message, LOGGER, res);
    }

    private void process(ParsedRoutePattern uri) throws IOException {
        try {
            int boardId = uri.getIntUriParam("boardId");

            Board board = new GetBoardDAO(con, boardId).access().getOutputParam();

            if (board == null) {
                ResponseUtil.sendResourceNotFound("Resource not found",
                        "EBI10",
                        "No board found for id %d ".formatted(boardId),
                        LOGGER,
                        res);
                return;
            }

            try (OutputStream out = res.getOutputStream()) {
                res.setStatus(HttpServletResponse.SC_OK);
                board.toJSON(out);
            }
        } catch (SQLException e) {
            ResponseUtil.sendInternalServerError(
                    "Unable to execute action %s".formatted(Actions.GET_BOARD),
                    "EBI15",
                    "Database error while executing request, please contact the system administrator to report this error.",
                    e,
                    LOGGER,
                    res);
        }
    }
}
