package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.BoardTable;
import it.unipd.dei.webapp.dao.tables.MoveTable;
import it.unipd.dei.webapp.dao.tables.TileTable;
import it.unipd.dei.webapp.game.Direction;
import it.unipd.dei.webapp.resource.entities.Board;
import it.unipd.dei.webapp.resource.entities.Move;
import it.unipd.dei.webapp.resource.entities.Tile;
import it.unipd.dei.webapp.util.MovementValidator;

import java.sql.Connection;

public final class UndoDAO extends AbstractDAO<Board> {

    private final MoveTable moveTable = new MoveTable();
    private final TileTable tileTable = new TileTable();
    private final BoardTable boardTable = new BoardTable(tileTable);
    private final int matchId;

    public UndoDAO(Connection con, int matchId) {
        super(con);
        this.matchId = matchId;
    }

    @Override
    protected void doAccess() throws Exception {
        con.setAutoCommit(false);
        // Retrieve the current board.
        Board board = boardTable.getBoardByMatchId(con, matchId).orElseThrow();

        // Retrieve the last move.
        Move lastMove = moveTable.getLastMoveByMatchId(con, matchId).orElseThrow();

        // Find the tile corresponding to the last move.
        Tile tile = board.getTileById(lastMove.getTileId()).orElseThrow();

        // Compute the undo offsets.
        Direction originalDirection = Direction.fromCode(lastMove.getDirection());
        Direction oppositeDirection = Direction.opposite(originalDirection);

        // Update the tile’s position in the database.
        tileTable.moveTile(con, tile.getId(), oppositeDirection);

        // Update the in-memory board: compute the undone tile using the new helper.
        Tile undoneTile = MovementValidator.applyOppositeMovement(tile, originalDirection);

        // Delete the last move from the database using the new method.
        moveTable.deleteLastMovement(con, matchId);

        // Return composite result.
        outputParam = board.withNewTile(undoneTile);
        con.commit();
    }
}
