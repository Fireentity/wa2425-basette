package it.unipd.dei.webapp.resource;

/**
 * Enumeration of possible movement directions for tiles.
 */
public enum Direction {
    RIGHT(1, 0),
    LEFT(-1, 0),
    TOP(0, -1),
    DOWN(0, 1);

    private final int x;
    private final int y;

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
            case TOP -> DOWN;
            case DOWN -> TOP;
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
            case 3 -> TOP;
            case 4 -> DOWN;
            default -> throw new IllegalArgumentException("Invalid direction code: " + code);
        };
    }
}
