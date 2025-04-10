package it.unipd.dei.webapp.rest.resources.implementation;

import it.unipd.dei.webapp.dao.implementation.UndoDAO;
import it.unipd.dei.webapp.resource.entities.Board;
import it.unipd.dei.webapp.rest.resources.AbstractRR;
import it.unipd.dei.webapp.rest.resources.RoutePattern;
import it.unipd.dei.webapp.util.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

public final class UndoRR extends AbstractRR {

    public static final RoutePattern URL_PATTERN = new RoutePattern("/reset/{matchId}");

    public UndoRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super("UNDO", req, res, con);
    }

    @Override
    protected void doServe() throws IOException {
        try {
            int matchId = URL_PATTERN.parse(req.getRequestURI()).getInt("matchId", LOGGER);

            UndoDAO undoDAO = new UndoDAO(con, matchId);
            undoDAO.access();
            Board updatedBoard = undoDAO.getOutputParam();

            res.setStatus(HttpServletResponse.SC_OK);
            updatedBoard.toJSON(res.getOutputStream());
        } catch (SQLException e) {
            ErrorCode.INVALID_DATABASE_OPERATION.sendError(LOGGER, res, e);
        } catch (Exception e) {
            ErrorCode.UNEXPECTED_UNDO_ERROR.sendError(LOGGER, res, e);
        }
    }
}
