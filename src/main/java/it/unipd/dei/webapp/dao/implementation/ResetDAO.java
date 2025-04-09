package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.BoardTable;
import it.unipd.dei.webapp.dao.tables.MoveTable;
import it.unipd.dei.webapp.dao.tables.TileTable;
import it.unipd.dei.webapp.resource.entities.Board;

import java.sql.Connection;

public final class ResetDAO extends AbstractDAO<Board> {

    private final int matchId;
    private final MoveTable moveTable = new MoveTable();
    private final BoardTable boardTable = new BoardTable(new TileTable());

    /**
     * Creates a new ResetDAO.
     *
     * @param con the database connection.
     * @param matchId the match identifier for which the board must be reset.
     */
    public ResetDAO(final Connection con,
                    int matchId) {
        super(con);
        this.matchId = matchId;
    }

    @Override
    protected void doAccess() throws Exception {
        // Start a transaction
        con.setAutoCommit(false);
        try {
            // Get the initial board configuration using the start configuration id.
            Board initialBoard = boardTable.getInitialBoardByMatchId(con, matchId).orElseThrow();

            boardTable.updateBoardByMatchId(con, matchId,
                    initialBoard.getWidth(),
                    initialBoard.getHeight(),
                    initialBoard.getExitX(),
                    initialBoard.getExitY());

            moveTable.deleteAllMovesByMatchId(con, matchId);

            // Commit the transaction.
            con.commit();

            outputParam = initialBoard;
        } catch (Exception e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }
}
