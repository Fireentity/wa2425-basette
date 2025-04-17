package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.BoardTable;
import it.unipd.dei.webapp.dao.tables.MatchTable;
import it.unipd.dei.webapp.dao.tables.MoveTable;
import it.unipd.dei.webapp.dao.tables.TileTable;
import it.unipd.dei.webapp.exceptions.MatchAlreadyFinishedException;
import it.unipd.dei.webapp.exceptions.MatchNotFoundException;
import it.unipd.dei.webapp.exceptions.MoveTileException;
import it.unipd.dei.webapp.exceptions.TileNotFoundException;
import it.unipd.dei.webapp.game.Direction;
import it.unipd.dei.webapp.resource.entities.Board;
import it.unipd.dei.webapp.resource.entities.Match;
import it.unipd.dei.webapp.resource.entities.Tile;
import it.unipd.dei.webapp.util.MovementValidator;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for handling the movement of a tile in a match.
 * <p>
 * This DAO performs the following responsibilities in its {@code doAccess()} method:
 * <ul>
 *     <li>Fetches the current match, board, and tiles for a given match ID</li>
 *     <li>Validates whether the tile movement is legal</li>
 *     <li>Updates the tile's position</li>
 *     <li>Persists the movement in the database</li>
 *     <li>Marks the match as finished if the tile reaches the goal</li>
 * </ul>
 */
public final class MoveTileDAO extends AbstractDAO<Void> {

    /**
     * The identifier of the match in which the move is being made.
     */
    private final int matchId;

    /**
     * The identifier of the tile being moved.
     */
    private final int tileId;

    /**
     * The direction in which the tile should be moved.
     */
    private final Direction direction;

    /**
     * DAO helper for accessing tile-related table operations.
     */
    private final TileTable tileTable = new TileTable();

    /**
     * DAO helper for accessing board-related table operations.
     */
    private final BoardTable boardTable = new BoardTable();

    /**
     * DAO helper for accessing match-related table operations.
     */
    private final MatchTable matchTable = new MatchTable();

    /**
     * DAO helper for accessing move history-related table operations.
     */
    private final MoveTable moveTable = new MoveTable();

    /**
     * Creates a new {@code MoveTileDAO} for performing a tile move.
     *
     * @param con       The connection to the database.
     * @param matchId   The ID of the match in which the tile is being moved.
     * @param tileId    The ID of the tile to be moved.
     * @param direction The direction in which the tile will be moved.
     */
    public MoveTileDAO(final Connection con, int matchId, int tileId, Direction direction) {
        super(con);
        this.matchId = matchId;
        this.tileId = tileId;
        this.direction = direction;
    }

    /**
     * Executes the tile move within the database.
     * <p>
     * This method:
     * <ul>
     *     <li>Fetches the current match, board, and tile info</li>
     *     <li>Validates the move using the {@link MovementValidator}</li>
     *     <li>Records the move in the move history</li>
     *     <li>Updates the tile's position in the database</li>
     *     <li>Ends the match if the moved tile has reached the exit position</li>
     * </ul>
     *
     * @throws Exception if a database or logic error occurs.
     */
    @Override
    protected void doAccess() throws Exception {
        con.setAutoCommit(false);

        Match match = matchTable.getMatchById(con, matchId);

        if(match == null) {
            throw new MatchNotFoundException("Unable to find match with id " + matchId);
        }

        if(match.isFinished()) {
            throw new MatchAlreadyFinishedException("Match is already finished. Unable to move any tile.");
        }

        Board board = boardTable.getBoardById(con, match.getBoardId());
        if(board == null) {
            throw new IllegalStateException("Unable to find a board associated with the match id: " + matchId);
        }
        List<Tile> tiles = tileTable.getTilesByBoardId(con, match.getBoardId());

        // Find the tile to be moved on the board.
        Optional<Tile> currentTileOptional = tileTable.getTileById(con, tileId, board.getId());

        if(currentTileOptional.isEmpty()) {
            throw new TileNotFoundException("Unable to find a tile with id: " + tileId);
        }

        Tile currentTile = currentTileOptional.get();

        // Calculate the new position for the tile.
        Tile newTile = MovementValidator.calculateNewPosition(currentTile, direction);

        // Validate that the move is allowed.
        if (!MovementValidator.isMovementValid(currentTile, newTile, board, tiles)) {
            throw new MoveTileException("Invalid movement. The tile is overlapping another tile or is being moved outside of the board.");
        }

        if (newTile.isWinning() && newTile.getX() == board.getExitX() && newTile.getY() == board.getExitY()) {
            matchTable.finishMatch(con, matchId);
        }

        tileTable.moveTile(con, tileId, direction);
        moveTable.insertMove(con, tileId, matchId, direction);

        LOGGER.info("Tile updated for boardMatchId {} and tileId {}: moved by offsets ({}, {}).",
                matchId, tileId, direction.getX(), direction.getY());
        con.commit();
    }
}
