package it.unipd.dei.webapp.util;

import it.unipd.dei.webapp.game.Direction;
import it.unipd.dei.webapp.resource.entities.Board;
import it.unipd.dei.webapp.resource.entities.Tile;

public class MovementValidator {

    /**
     * Calculates the new tile position based on the provided movement direction.
     *
     * @param tile the current tile.
     * @param direction the movement direction.
     * @return a new Tile instance representing the tile at its new position.
     */
    public static Tile calculateNewPosition(Tile tile, Direction direction) {
        return tile.move(direction);
    }

    /**
     * Applies the opposite movement to a tile.
     * <p>
     * Given a tile and the original movement direction, this method computes the opposite
     * direction and returns a new Tile instance with the updated coordinates.
     * </p>
     *
     * @param tile the current tile.
     * @param originalDirection the direction originally applied.
     * @return a new Tile instance representing the tile after undoing the move.
     */
    public static Tile applyOppositeMovement(Tile tile, Direction originalDirection) {
        Direction opposite = Direction.opposite(originalDirection);
        return calculateNewPosition(tile, opposite);
    }

    public static boolean isMovementValid(Tile currentTile, Tile newTile, Board board)
            throws IllegalArgumentException {

        if (newTile.getX() < 0 || newTile.getY() < 0) {
            return false;
        }

        if (newTile.getX() + currentTile.getWidth() > board.getWidth() ||
                newTile.getY() + currentTile.getHeight() > board.getHeight()) {
            return false;
        }

        for (Tile t : board.getTiles().values()) {
            if (t.getId() != currentTile.getId()) {
                if (t.getX() == newTile.getX() && t.getY() == newTile.getY()) {
                    return false;
                }
            }
        }

        return true;
    }
}
