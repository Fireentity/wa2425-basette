package it.unipd.dei.webapp.filter;

import it.unipd.dei.webapp.dao.implementation.CanAccessMatchDAO;
import it.unipd.dei.webapp.resource.entities.User;
import it.unipd.dei.webapp.rest.resources.ParsedRoutePattern;
import it.unipd.dei.webapp.rest.resources.implementation.ReplayRR;
import jakarta.servlet.http.HttpServletRequest;

import java.sql.SQLException;

public class ReplayFilter extends AbstractAuthenticatedDatabaseFilter{
    @Override
    protected boolean doFilter(HttpServletRequest req, User user) throws SQLException {
        ParsedRoutePattern parsedRoutePattern = ReplayRR.URL_PATTERN.parse(req.getRequestURI());
        int matchId = parsedRoutePattern.getInt("matchId", LOGGER);

        return new CanAccessMatchDAO(getConnection(),matchId, user.id()).access().getOutputParam();
    }
}
