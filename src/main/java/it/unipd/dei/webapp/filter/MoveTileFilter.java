package it.unipd.dei.webapp.filter;

import it.unipd.dei.webapp.dao.implementation.CanAccessMatchDAO;
import it.unipd.dei.webapp.resource.entities.User;
import it.unipd.dei.webapp.resource.requests.MoveRequest;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.sql.SQLException;

public class MoveTileFilter extends AbstractAuthenticatedDatabaseFilter{
    @Override
    protected boolean doFilter(HttpServletRequest req, User user) throws SQLException, IOException {
        MoveRequest moveRequest = MoveRequest.fromJSON(req.getInputStream());

        return new CanAccessMatchDAO(getConnection(), moveRequest.getMatchId(), user.id()).access().getOutputParam();
    }
}
