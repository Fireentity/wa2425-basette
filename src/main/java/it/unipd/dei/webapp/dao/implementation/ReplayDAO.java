package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.BoardTable;
import it.unipd.dei.webapp.dao.tables.MoveTable;
import it.unipd.dei.webapp.dao.tables.TileTable;
import it.unipd.dei.webapp.resource.entities.Board;
import it.unipd.dei.webapp.resource.entities.Move;
import it.unipd.dei.webapp.resource.entities.ReplayData;

import java.sql.Connection;
import java.util.List;

/**
 * ReplayDAO retrieves both the board and all moves associated with a given match.
 */
public final class ReplayDAO extends AbstractDAO<ReplayData> {

    private final int matchId;
    private final BoardTable boardTable = new BoardTable(new TileTable());
    private final MoveTable moveTable = new MoveTable();

    public ReplayDAO(final Connection con, int matchId) {
        super(con);
        this.matchId = matchId;
    }

    @Override
    protected void doAccess() throws Exception {
        con.setAutoCommit(false);
        // Retrieve the board using the existing BoardTable.
        Board board = boardTable.getBoardByMatchId(con, matchId).orElseThrow();

        // Retrieve all moves for the match using MoveTable's dedicated method.
        List<Move> moves = moveTable.getMovesByMatchId(con, matchId);

        outputParam = new ReplayData(board, moves);
        con.commit();
    }
}
