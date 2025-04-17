package it.unipd.dei.webapp.util;

import it.unipd.dei.webapp.game.Direction;
import it.unipd.dei.webapp.resource.entities.Board;
import it.unipd.dei.webapp.resource.entities.Tile;

import java.util.List;

/**
 * Utility class responsible for validating and computing tile movements
 * in the Klotski puzzle game. to ensure that tile movements respect the
 * boundaries of the board and do not result in overlapping or out-of-bound tiles.
 * <p>
 * Provides methods to:
 * <ul>
 *     <li>Calculate the new position of a tile based on a movement direction</li>
 *     <li>Apply the opposite of a given movement</li>
 *     <li>Check whether a proposed movement is valid within a given board state</li>
 * </ul>
 */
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

    /**
     * Validates whether a proposed movement is allowed within the board constraints
     * and does not result in tile collisions.
     *
     * @param currentTile The tile being moved.
     * @param newTile     The proposed new position of the tile after movement.
     * @param board       The game board containing dimensions for boundary checks.
     * @param tiles       A list of all tiles currently on the board.
     * @return {@code true} if the movement is valid; {@code false} otherwise.
     * @throws IllegalArgumentException if input values are structurally invalid.
     */
    public static boolean isMovementValid(Tile currentTile, Tile newTile, Board board, List<Tile> tiles)
            throws IllegalArgumentException {

        if (newTile.getX() < 0 || newTile.getY() < 0) {
            return false;
        }

        if (newTile.getX() + currentTile.getWidth() > board.getWidth() ||
                newTile.getY() + currentTile.getHeight() > board.getHeight()) {
            return false;
        }

        for (Tile t : tiles) {
            if (t.getId() != currentTile.getId()) {
                if (t.getX() == newTile.getX() && t.getY() == newTile.getY()) {
                    return false;
                }
            }
        }

        return true;
    }
}
