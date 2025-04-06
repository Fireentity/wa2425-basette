package it.unipd.dei.webapp.resource.entities;

import com.fasterxml.jackson.core.JsonGenerator;
import it.unipd.dei.webapp.parser.ParsedJson;
import it.unipd.dei.webapp.parser.ResourceJsonParser;
import it.unipd.dei.webapp.resource.AbstractResource;

import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Represents the state of a Klotski game board, including its dimensions, exit point, and tile layout.
 * <p>
 * A board is composed of multiple {@link Tile} objects stored in a map, where each tile is identified by a unique ID.
 * The board also contains information about its dimensions and the coordinates of the exit point that determines a win.
 * <p>
 * This class is immutable—modifying the board (e.g., replacing tiles) returns a new {@code Board} instance.
 * It also supports JSON serialization and deserialization using the associated {@link ResourceJsonParser}.
 *
 */
public class Board extends AbstractResource {

    /**
     * A JSON parser {@code Board}.
     */
    public static final ResourceJsonParser<Board> PARSER = new ResourceJsonParser<>(Board::create)
            .addInt("id", Board::getId)
            .addInt("width", Board::getWidth)
            .addInt("height", Board::getHeight)
            .addInt("exitX", Board::getExitX)
            .addInt("exitY", Board::getExitY)
            .addObjectMap("tiles", Tile.PARSER, Board::getTiles);

    private final int id;
    private final int width;
    private final int height;
    private final int exitX;
    private final int exitY;
    private final Map<Integer, Tile> tiles;

    public Board(int id, int width, int height, int exitX, int exitY, List<Tile> tiles) {
        this(id, width, height, exitX, exitY, tiles.stream().collect(Collectors.toMap(Tile::getId, Function.identity())));
    }

    /**
     * Internal constructor.
     *
     * @param width     the board's width
     * @param height    the board's height
     * @param exitX     x-coordinate of the exit
     * @param exitY     y-coordinate of the exit
     * @param tiles     a map of tile ID to Tile
     */
    private Board(int id, int width, int height, int exitX, int exitY, Map<Integer, Tile> tiles) {
        this.id = id;
        this.width = width;
        this.height = height;
        this.exitX = exitX;
        this.exitY = exitY;
        this.tiles = tiles;
    }


    /**
     * Factory method used by the JSON parser to create a {@code Board} object from a parsed JSON object.
     *
     * @param json the parsed JSON containing board data
     * @return a new {@code Board} instance
     */
    private static Board create(ParsedJson json) {
        return new Board(
                json.get("id"),
                json.get("width"),
                json.get("height"),
                json.get("exitX"),
                json.get("exitY"),
                json.<Map<Integer, Tile>>get("tiles")
        );
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getExitX() {
        return exitX;
    }

    public int getExitY() {
        return exitY;
    }

    public int getId() {
        return id;
    }

    public Map<Integer, Tile> getTiles() {
        return tiles;
    }

    /**
     * Retrieves a tile by its ID.
     *
     * @param tileId the ID of the tile
     * @return an {@link Optional} containing the tile if present, or empty if not
     */
    public Optional<Tile> getTileById(int tileId) {
        return Optional.ofNullable(tiles.get(tileId));
    }

    /**
     * Checks if a tile exists with the specified ID.
     *
     * @param tileId the ID to check
     * @return {@code true} if the tile exists, {@code false} otherwise
     */
    public boolean tileExists(int tileId) {
        return tiles.containsKey(tileId);
    }

    /**
     * Creates a new Board instance with a specific tile replaced.
     *
     * @param tile the tile to insert
     * @return a new {@code Board} with the updated tile
     * @throws IllegalArgumentException if the tile ID does not exist
     */
    public Board withNewTile(Tile tile) {
        if (!tileExists(tile.getId())) {
            throw new IllegalArgumentException("Tile " + tile.getId() + " does not exist");
        }

        Map<Integer, Tile> newTiles = new HashMap<>(tiles);
        newTiles.put(tile.getId(), tile);
        return new Board(id, width, height, exitX, exitY, newTiles);
    }

    /**
     * Creates a new {@code Board} instance with a completely new list of tiles.
     *
     * @param tiles the new list of tiles
     * @return a new {@code Board} instance
     */
    public Board withNewTiles(List<Tile> tiles) {
        return new Board(id, width, height, exitX, exitY, tiles);
    }

    /**
     * Converts this {@code Board} object to a JSON representation.
     *
     * @param out the OutputStream to write the JSON to
     * @throws IOException if an error occurs during the JSON writing process
     */
    @Override
    public void writeJSON(OutputStream out) throws IOException {
        try (JsonGenerator jg = JSON_FACTORY.createGenerator(out)) {
            PARSER.toJson(this, jg);
        } catch (IOException e) {
            throw new IOException("Error while writing Board to JSON", e);
        }
    }
}
