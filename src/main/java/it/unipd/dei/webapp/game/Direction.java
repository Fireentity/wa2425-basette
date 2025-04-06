package it.unipd.dei.webapp.game;


/**
 * Enumeration representing the possible movement directions for tiles on the Klotski board.
 * <p>
 * Each direction corresponds to a delta movement in the x and y coordinates.
 * </p>
 */
public enum Direction {

    /**
     * Move one unit to the right (positive x direction).
     */
    RIGHT(1, 0),

    /**
     * Move one unit to the left (negative x direction).
     */
    LEFT(-1, 0),

    /**
     * Move one unit down (negative y direction).
     */
    DOWN(0, -1),

    /**
     * Move one unit up (positive y direction).
     */
    UP(0, 1);

    /**
     * Horizontal displacement associated with the direction.
     */
    private final int x;

    /**
     * Vertical displacement associated with the direction.
     */
    private final int y;

    /**
     * Constructs a direction with the specified x and y displacements.
     *
     * @param x the horizontal movement delta
     * @param y the vertical movement delta
     */
    Direction(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /** @return the horizontal component of this direction */
    public int getX() {
        return x;
    }

    /** @return the vertical component of this direction */
    public int getY() {
        return y;
    }

    /**
     * Returns the opposite of the given direction.
     *
     * @param direction the direction to invert
     * @return the opposite direction
     * @throws IllegalStateException if no opposite is defined
     */
    public static Direction opposite(Direction direction) {
        return switch (direction) {
            case DOWN -> UP;
            case UP -> DOWN;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }

    /**
     * Returns a Direction corresponding to the given short code.
     * <p>
     * Mapping is as follows:
     * <ul>
     *   <li>1: RIGHT</li>
     *   <li>2: LEFT</li>
     *   <li>3: TOP</li>
     *   <li>4: DOWN</li>
     * </ul>
     * </p>
     *
     * @param code the short code.
     * @return the corresponding Direction.
     * @throws IllegalArgumentException if the code is not valid.
     */
    public static Direction fromCode(short code) {
        return switch (code) {
            case 1 -> RIGHT;
            case 2 -> LEFT;
            case 3 -> DOWN;
            case 4 -> UP;
            default -> throw new IllegalArgumentException("Invalid direction code: " + code);
        };
    }
}
