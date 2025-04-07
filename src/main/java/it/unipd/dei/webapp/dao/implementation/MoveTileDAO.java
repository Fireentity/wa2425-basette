package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.BoardTable;
import it.unipd.dei.webapp.dao.tables.MatchTable;
import it.unipd.dei.webapp.dao.tables.TileTable;
import it.unipd.dei.webapp.game.Direction;
import it.unipd.dei.webapp.resource.entities.Board;
import it.unipd.dei.webapp.resource.entities.Tile;
import it.unipd.dei.webapp.util.MovementValidator;

import java.sql.Connection;

public final class MoveTileDAO extends AbstractDAO<Board> {

    private final int matchId;
    private final int tileId;
    private final Direction direction;
    private final TileTable tileTable = new TileTable();
    private final BoardTable boardTable = new BoardTable(tileTable);
    private final MatchTable matchTable = new MatchTable();

    public MoveTileDAO(final Connection con, int matchId, int tileId, Direction direction) {
        super(con);
        this.matchId = matchId;
        this.tileId = tileId;
        this.direction = direction;
    }

    @Override
    protected void doAccess() throws Exception {
        con.setAutoCommit(false);
        // Retrieve the current board state for the match.
        Board board = boardTable.getBoardByMatchId(con, matchId).orElseThrow();

        // Find the tile to be moved on the board.
        Tile currentTile = board.getTileById(tileId).orElseThrow();

        // Calculate the new position for the tile.
        Tile newTile = MovementValidator.calculateNewPosition(currentTile, direction);

        // Validate that the move is allowed.
        if (!MovementValidator.isMovementValid(currentTile, newTile, board)) {
            this.outputParam = board;
            return;
        }

        if (newTile.isWinning() && newTile.getX() == board.getExitX() && newTile.getY() == board.getExitY()) {
            matchTable.finishMatch(con, matchId);
        }

        tileTable.moveTile(con, tileId, direction);
        this.outputParam = board.withNewTile(newTile);
        LOGGER.info("Tile updated for boardMatchId {} and tileId {}: moved by offsets ({}, {}).",
                matchId, tileId, direction.getX(), direction.getY());

        con.commit();
    }
}
