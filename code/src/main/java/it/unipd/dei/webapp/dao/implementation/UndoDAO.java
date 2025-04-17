package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.BoardTable;
import it.unipd.dei.webapp.dao.tables.MatchTable;
import it.unipd.dei.webapp.dao.tables.MoveTable;
import it.unipd.dei.webapp.dao.tables.TileTable;
import it.unipd.dei.webapp.exceptions.MatchAlreadyFinishedException;
import it.unipd.dei.webapp.exceptions.MatchNotFoundException;
import it.unipd.dei.webapp.exceptions.UndoMoveException;
import it.unipd.dei.webapp.game.Direction;
import it.unipd.dei.webapp.resource.entities.Board;
import it.unipd.dei.webapp.resource.entities.Match;
import it.unipd.dei.webapp.resource.entities.Move;
import it.unipd.dei.webapp.resource.entities.Tile;

import java.sql.Connection;
import java.util.Optional;

/**
 * Data Access Object (DAO) for performing an undo operation on the most recent move
 * made in a Klotski match.
 * <p>
 * This DAO:
 * <ul>
 *     <li>Finds the last recorded move for a match</li>
 *     <li>Moves the corresponding tile in the opposite direction</li>
 *     <li>Deletes the move record from the database</li>
 *     <li>Commits the changes and returns the updated board</li>
 * </ul>
 */
public final class UndoDAO extends AbstractDAO<Void> {

    /**
     * DAO helper for accessing the {@code move} table.
     */
    private final MoveTable moveTable = new MoveTable();

    /**
     * DAO helper for accessing the {@code tile} table.
     */
    private final TileTable tileTable = new TileTable();

    /**
     * DAO helper for accessing the {@code board} table.
     */
    private final BoardTable boardTable = new BoardTable();

    /**
     * DAO helper for accessing the {@code match} table.
     */
    private final MatchTable matchTable = new MatchTable();

    /**
     * The ID of the match where the undo operation will be performed.
     */
    private final int matchId;

    /**
     * Constructs a new {@code UndoDAO} instance for undoing the latest move in a given match.
     *
     * @param con     the database connection.
     * @param matchId the ID of the match in which the undo operation is executed.
     */
    public UndoDAO(Connection con, int matchId) {
        super(con);
        this.matchId = matchId;
    }

    /**
     * Executes the undo operation:
     * <ol>
     *     <li>Checks if the match is still active</li>
     *     <li>Retrieves the last recorded move</li>
     *     <li>Finds the tile affected by the move</li>
     *     <li>Applies the opposite movement to the tile</li>
     *     <li>Deletes the move record from the database</li>
     *     <li>Commits the changes</li>
     * </ol>
     * If the match is finished or no moves exist, the operation is skipped.
     *
     * @throws Exception if any database access error occurs. Transaction is rolled back on failure.
     */
    @Override
    protected void doAccess() throws Exception {
        con.setAutoCommit(false);
        // Retrieve the current board.
        Match match = matchTable.getMatchById(con, matchId);
        if (match == null) {
            throw new MatchNotFoundException("Unable to find match with id " + matchId);
        }

        if (match.isFinished()) {
            throw new MatchAlreadyFinishedException("Match is already finished.");
        }

        // Retrieve the last move.
        Optional<Move> lastMoveOptional = moveTable.getLastMoveByMatchId(con, matchId);

        if (lastMoveOptional.isEmpty()) {
            throw new UndoMoveException("No move found. Unable to undo move.");
        }

        Move lastMove = lastMoveOptional.get();

        // Find the tile corresponding to the last move.
        Board board = boardTable.getBoardById(con, match.getBoardId());
        if (board == null) {
            throw new IllegalStateException("Unable to find a board associated with the match id: " + matchId);
        }
        Tile tile = tileTable.getTileById(con, lastMove.getTileId(), board.getId()).orElseThrow();

        // Compute the undo offsets.
        Direction originalDirection = lastMove.getDirection();
        Direction oppositeDirection = Direction.opposite(originalDirection);

        // Update the tile’s position in the database.
        tileTable.moveTile(con, tile.getId(), oppositeDirection);

        // Delete the last move from the database using the new method.
        moveTable.deleteLastMovement(con, matchId);

        // Return composite result.
        con.commit();
    }
}
