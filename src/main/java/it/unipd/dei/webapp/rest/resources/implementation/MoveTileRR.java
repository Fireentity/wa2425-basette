package it.unipd.dei.webapp.rest.resources.implementation;

import it.unipd.dei.webapp.dao.implementation.MoveTileDAO;
import it.unipd.dei.webapp.resource.entities.Actions;
import it.unipd.dei.webapp.resource.entities.Board;
import it.unipd.dei.webapp.resource.requests.MoveRequest;
import it.unipd.dei.webapp.rest.resources.AbstractRR;
import it.unipd.dei.webapp.util.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

public final class MoveTileRR extends AbstractRR {

    public MoveTileRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super(Actions.MOVE_TILE, req, res, con);
    }

    @Override
    protected void doServe() throws IOException {
        try {

            MoveRequest moveRequest = MoveRequest.fromJSON(req.getInputStream());

            Board board  = new MoveTileDAO(con,
                    moveRequest.getMatchId(),
                    moveRequest.getTileId(),
                    moveRequest.getDirection()).access().getOutputParam();

            LOGGER.info("Mossa registrata e board aggiornata per match {}, tile {} spostata.",
                    moveRequest.getMatchId(), moveRequest.getTileId());

            res.setStatus(HttpServletResponse.SC_OK);
            board.toJSON(res.getOutputStream());
        } catch (NumberFormatException e) {
            ErrorCode.WRONG_FORMAT.sendWarn(LOGGER,res, e);
        } catch (SQLException e) {
            ErrorCode.INVALID_DATABASE_OPERATION.sendError(LOGGER, res, e);
        } catch (IOException e) {
            ErrorCode.INVALID_IO_OPERATION.sendError(LOGGER, res, e);
        }
    }
}
