package it.unipd.dei.webapp.config;

import it.unipd.dei.webapp.parser.ParsedJson;
import it.unipd.dei.webapp.parser.ResourceJsonParser;

import java.util.List;

/**
 * Represents a configuration for initializing a Klotski game board.
 * <p>
 * This configuration includes board dimensions, the exit position,
 * and the layout of the tiles. It is typically loaded from a JSON
 * file and used to start a new game session.
 * </p>
 * Note that it is different from the {@code Board} entity object in the sense
 * that a {@code BoardConfig} has no id and is only contains the properties of
 * a {@code Board} object.
 */
public class BoardConfig extends AbstractConfig {

    /**
     * A static parser used for serializing and deserializing {@code BoardConfig} objects.
     */
    public static final ResourceJsonParser<BoardConfig> PARSER = new ResourceJsonParser<>(BoardConfig::create)
            .addInt("width", BoardConfig::getWidth)
            .addInt("height", BoardConfig::getHeight)
            .addInt("exitX", BoardConfig::getExitX)
            .addInt("exitY", BoardConfig::getExitY)
            .addList("tiles", TileConfig.PARSER, BoardConfig::getTiles);

    /**
     * The width of the board.
     */
    private final int width;

    /**
     * The height of the board.
     */
    private final int height;
    /**
     * The X-coordinate of the exit position.
     */
    private final int exitX;

    /**
     * The list of tile configurations for the initial setup.
     */
    private final int exitY;

    /**
     * The list of tile configurations for the initial setup.
     */
    private final List<TileConfig> tiles;

    /**
     * Constructs a new {@code BoardConfig}.
     *
     * @param width  the width of the board
     * @param height the height of the board
     * @param exitX  the horizontal position of the board's exit
     * @param exitY  the vertical position of the board's exit
     * @param tiles  the list of tile configurations to place on the board
     */
    public BoardConfig(int width, int height, int exitX, int exitY, List<TileConfig> tiles) {
        this.width = width;
        this.height = height;
        this.exitX = exitX;
        this.exitY = exitY;
        this.tiles = tiles;
    }

    /**
     * Factory method to create a {@code BoardConfig} from parsed JSON data.
     *
     * @param json the parsed JSON input
     * @return a {@code BoardConfig} instance
     */
    private static BoardConfig create(ParsedJson json) {
        return new BoardConfig(
                json.get("width"),
                json.get("height"),
                json.get("exitX"),
                json.get("exitY"),
                json.get("tiles")
        );
    }

    /**
     * Gets the board width.
     *
     * @return the number of columns on the board
     */
    public int getWidth() {
        return width;
    }

    /**
     * Gets the X-coordinate of the exit.
     *
     * @return the horizontal position of the exit
     */
    public int getHeight() {
        return height;
    }

    /**
     * Gets the X-coordinate of the exit.
     *
     * @return the horizontal position of the exit
     */
    public int getExitX() {
        return exitX;
    }

    /**
     * Gets the Y-coordinate of the exit.
     *
     * @return the vertical position of the exit
     */
    public int getExitY() {
        return exitY;
    }

    /**
     * Gets the list of tile configurations for the board.
     *
     * @return the list of {@link TileConfig} instances
     */
    public List<TileConfig> getTiles() {
        return tiles;
    }
}
