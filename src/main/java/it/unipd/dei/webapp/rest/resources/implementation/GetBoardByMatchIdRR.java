package it.unipd.dei.webapp.rest.resources.implementation;

import it.unipd.dei.webapp.dao.implementation.GetBoardDAO;
import it.unipd.dei.webapp.resource.entities.Board;
import it.unipd.dei.webapp.resource.entities.Message;
import it.unipd.dei.webapp.rest.resources.AbstractRR;
import it.unipd.dei.webapp.rest.resources.ParsedRoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePattern;
import it.unipd.dei.webapp.util.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

public final class GetBoardByMatchIdRR extends AbstractRR {

    public static final RoutePattern URL_PATTERN = new RoutePattern("/board/{matchId}");

    public GetBoardByMatchIdRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super("GET_BOARD_BY_MATCH_ID", req, res, con);
    }

    @Override
    protected void doServe() throws IOException {
        try {
            ParsedRoutePattern parsedRoutePattern = URL_PATTERN.parse(req.getRequestURI());
            int matchId = parsedRoutePattern.getInt("matchId", LOGGER);

            Board board = new GetBoardDAO(con, matchId).access().getOutputParam();

            if (board == null) {
                Message m = new Message("Board not found for match id " + matchId);
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                m.toJSON(res.getOutputStream());
                return;
            }

            LOGGER.info("Board successfully retrieved for match id {}", matchId);
            res.setStatus(HttpServletResponse.SC_OK);
            board.toJSON(res.getOutputStream());
        } catch (SQLException ex) {
            ErrorCode.INVALID_DATABASE_OPERATION.sendError(LOGGER, res, ex);
            LOGGER.error("Database error retrieving board.", ex);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            new Message("Database error retrieving board.", "E5A1", ex.getMessage()).toJSON(res.getOutputStream());
        } catch (Exception e) {
            ErrorCode.UNEXPECTED_BOARD_RETRIEVAL_ERROR.sendError(LOGGER, res, e);
        }
    }
}
