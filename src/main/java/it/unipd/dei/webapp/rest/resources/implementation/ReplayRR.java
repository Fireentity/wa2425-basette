package it.unipd.dei.webapp.rest.resources.implementation;

import it.unipd.dei.webapp.dao.implementation.CanAccessMatchDAO;
import it.unipd.dei.webapp.dao.implementation.ReplayDAO;
import it.unipd.dei.webapp.resource.entities.ReplayData;
import it.unipd.dei.webapp.resource.entities.User;
import it.unipd.dei.webapp.rest.resources.AbstractRR;
import it.unipd.dei.webapp.rest.resources.ParsedRoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePattern;
import it.unipd.dei.webapp.util.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;


public final class ReplayRR extends AbstractRR {
    public static final RoutePattern URL_PATTERN = new RoutePattern(
            "/replay/{matchId}"
    );

    public ReplayRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super("REPLAY", req, res, con);
    }

    @Override
    protected void doServe() throws IOException {
        try {

            ParsedRoutePattern parsedRoutePattern = URL_PATTERN.parse(req.getRequestURI());
            int matchId = parsedRoutePattern.getInt("matchId", LOGGER);

            // Use ReplayDAO to retrieve the replay data (both board and moves).
            ReplayData replayData = new ReplayDAO(con, matchId).access().getOutputParam();

            if (replayData == null) {
                ErrorCode.RESOURCE_NOT_FOUND.sendWarn(LOGGER, res);
                return;
            }

            LOGGER.info("Replay data successfully retrieved for match id {}", matchId);
            res.setStatus(HttpServletResponse.SC_OK);

        } catch (SQLException e) {
            ErrorCode.INVALID_DATABASE_OPERATION.sendError(LOGGER, res, e);
        }  catch (Exception e) {
            ErrorCode.UNEXPECTED_REPLAY_ERROR.sendError(LOGGER, res, e);
        }
    }

    public static boolean canAccess(User user, HttpServletRequest req, Connection con) throws SQLException {
        ParsedRoutePattern parsedRoutePattern = URL_PATTERN.parse(req.getRequestURI());
        int matchId = parsedRoutePattern.getInt("matchId", LOGGER);

        return new CanAccessMatchDAO(con,matchId, user.id()).access().getOutputParam();
    }
}
