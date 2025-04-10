package it.unipd.dei.webapp.rest.resources.implementation;

import it.unipd.dei.webapp.dao.implementation.ResetDAO;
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

public final class ResetRR extends AbstractRR {

    public static final RoutePattern URL_PATTERN = new RoutePattern("/reset/{matchId}");

    public ResetRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super("RESET", req, res, con);
    }

    @Override
    protected void doServe() throws IOException {
        try {
            // Parse the matchId from the request URI.
            ParsedRoutePattern parsedRoutePattern = URL_PATTERN.parse(req.getRequestURI());
            int matchId = parsedRoutePattern.getInt("matchId", LOGGER);

            // Use ResetDAO to reset the board for the specified match.
            Board board = new ResetDAO(con, matchId)
                    .access()
                    .getOutputParam();

            if (board == null) {
                Message m = new Message("Reset failed: board not found for match id " + matchId);
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                m.toJSON(res.getOutputStream());
                return;
            }

            LOGGER.info("Board reset successfully for match id {}", matchId);
            res.setStatus(HttpServletResponse.SC_OK);
            board.toJSON(res.getOutputStream());
        } catch (SQLException ex) {
            ErrorCode.INVALID_DATABASE_OPERATION.sendError(LOGGER, res, ex);
        } catch (Exception ex) {
            ErrorCode.UNEXPECTED_RESET_ERROR.sendError(LOGGER, res, ex);
        }
    }
}
