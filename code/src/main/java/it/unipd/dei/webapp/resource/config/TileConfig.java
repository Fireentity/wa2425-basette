package it.unipd.dei.webapp.resource.config;

import com.fasterxml.jackson.core.JsonGenerator;
import it.unipd.dei.webapp.parser.ParsedJson;
import it.unipd.dei.webapp.parser.ResourceJsonParser;
import it.unipd.dei.webapp.resource.AbstractResource;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Represents the configuration of a single tile on the Klotski board.
 * <p>
 * This is typically used when loading predefined board layouts from JSON files
 * before starting a new match.
 * Note that it is different from the {@code Tile} entity object in the sense
 * that a {@code TileConfig} has no id and is only contains the properties of
 * a {@code Tile} object.
 * </p>
 */
public class TileConfig extends AbstractResource {

    /**
     * A JSON parser to serialize/deserialize {@code TileConfig} objects.
     */
    public static final ResourceJsonParser<TileConfig> PARSER = new ResourceJsonParser<>(TileConfig::create)
            .addIntNotNull("width", TileConfig::getWidth)
            .addIntNotNull("height", TileConfig::getHeight)
            .addIntNotNull("x", TileConfig::getX)
            .addIntNotNull("y", TileConfig::getY)
            .addBooleanNotNull("winning", TileConfig::isWinning);
    /**
     * The width of the tile.
     */
    private final int width;
    /**
     * The height of the tile.
     */
    private final int height;

    /**
     * The x-coordinate of the tile's top-left corner.
     */
    private final int x;
    /**
     * The y-coordinate of the tile's top-left corner.
     */
    private final int y;

    private final boolean winning;

    /**
     * Constructs a {@code TileConfig} with specified dimensions and position.
     *
     * @param width  the width of the tile
     * @param height the height of the tile
     * @param x      the initial x-coordinate
     * @param y      the initial y-coordinate
     */
    public TileConfig(int width, int height, int x, int y, boolean winning) {
        this.width = width;
        this.height = height;
        this.x = x;
        this.y = y;
        this.winning = winning;
    }

    /**
     * Factory method used by the JSON parser to construct a {@code TileConfig}.
     *
     * @param json the parsed JSON data
     * @return a new {@code TileConfig} instance
     */
    private static TileConfig create(ParsedJson json) {
        return new TileConfig(
                json.get("width"),
                json.get("height"),
                json.get("x"),
                json.get("y"),
                json.get("winning")
        );
    }

    /**
     * Returns the tile's width.
     *
     * @return the width
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns the tile's height.
     *
     * @return the height
     */
    public int getHeight() {
        return height;
    }

    /**
     * Returns the tile's x-coordinate.
     *
     * @return the x position
     */
    public int getX() {
        return x;
    }

    /**
     * Returns the tile's y-coordinate.
     *
     * @return the y position
     */
    public int getY() {
        return y;
    }

    public boolean isWinning() {
        return winning;
    }

    @Override
    protected void writeJSON(OutputStream out) throws IOException {
        try (JsonGenerator generator = JSON_FACTORY.createGenerator(out)) {
            PARSER.toJson(this,generator);
            generator.flush();
        }
    }
}
