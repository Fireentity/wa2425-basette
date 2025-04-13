package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.BoardTable;
import it.unipd.dei.webapp.dao.tables.MatchTable;
import it.unipd.dei.webapp.dao.tables.MoveTable;
import it.unipd.dei.webapp.dao.tables.TileTable;
import it.unipd.dei.webapp.exceptions.MatchAlreadyFinishedException;
import it.unipd.dei.webapp.exceptions.MatchNotFoundException;
import it.unipd.dei.webapp.resource.config.TileConfig;
import it.unipd.dei.webapp.resource.entities.Board;
import it.unipd.dei.webapp.resource.entities.Match;
import it.unipd.dei.webapp.resource.entities.Tile;

import java.sql.Connection;
import java.util.List;

/**
 * Data Access Object (DAO) responsible for resetting the current board state of a match.
 * <p>
 * This class reverts a match to its initial state by:
 * <ul>
 *     <li>Deleting all performed moves</li>
 *     <li>Restoring the board tiles to their starting configuration</li>
 *     <li>Returning the initial board as the result</li>
 * </ul>
 */
public final class ResetDAO extends AbstractDAO<Board> {

    /**
     * The ID of the match whose board should be reset.
     */
    private final int matchId;

    /**
     * DAO helper for accessing the {@code move} table to delete moves.
     */
    private final MoveTable moveTable = new MoveTable();

    /**
     * DAO helper for accessing the {@code board} table.
     */
    private final BoardTable boardTable = new BoardTable();

    /**
     * DAO helper for accessing the {@code tile} table.
     */
    private final TileTable tileTable = new TileTable();

    /**
     * DAO helper for accessing the {@code match} table.
     */
    private final MatchTable matchTable = new MatchTable();

    /**
     * Constructs a new {@code ResetDAO} for resetting the board of a specific match.
     *
     * @param con     the database connection.
     * @param matchId the identifier of the match to be reset.
     */
    public ResetDAO(final Connection con, int matchId) {
        super(con);
        this.matchId = matchId;
    }

    /**
     * Executes the reset operation:
     * <ul>
     *     <li>Checks whether the match is finished (if so, returns the current board without modifying it)</li>
     *     <li>Fetches the initial board and tile configuration</li>
     *     <li>Deletes all moves and current tiles</li>
     *     <li>Re-inserts the initial tiles</li>
     *     <li>Commits the transaction and sets the result as the initial board</li>
     * </ul>
     *
     * @throws Exception if any part of the reset operation fails. Rolls back on error.
     */
    @Override
    protected void doAccess() throws Exception {
        // Start a transaction
        con.setAutoCommit(false);
        try {
            Match match = matchTable.getMatchById(con, matchId);

            if(match == null) {
                throw new MatchNotFoundException("Unable to find match with id " + matchId);
            }

            if(match.isFinished()) {
                throw new MatchAlreadyFinishedException("Match already finished");
            }

            Board currentBoard = boardTable.getBoardById(con, match.getBoardId());
            if(currentBoard == null) {
                throw new IllegalStateException("Unable to find a board associated with the match id: " + matchId);
            }
            if(match.isFinished()) {
                this.outputParam = currentBoard;
                return;
            }

            List<TileConfig> initialTiles = tileTable.getInitialBoardTilesByMatchId(con, matchId)
                    .stream()
                    .map(Tile::toConfig)
                    .toList();

            moveTable.deleteAllMovesByMatchId(con, matchId);
            tileTable.deleteTilesByBoardId(con, currentBoard.getId());
            tileTable.insertTiles(con, currentBoard.getId(), initialTiles);

            // Commit the transaction.
            con.commit();

        } catch (Exception e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }
}
