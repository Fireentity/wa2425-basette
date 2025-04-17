package it.unipd.dei.webapp.resource.entities;

import com.fasterxml.jackson.core.JsonGenerator;
import it.unipd.dei.webapp.game.Direction;
import it.unipd.dei.webapp.parser.ParsedJson;
import it.unipd.dei.webapp.parser.ResourceJsonParser;
import it.unipd.dei.webapp.resource.AbstractResource;
import it.unipd.dei.webapp.resource.config.TileConfig;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Concrete implementation of a rectangular tile.
 * <p>
 * Each tile is defined by a unique identifier, size (width and height), position (x and y),
 * a boolean flag indicating whether it is the winning tile, and a reference to the board it belongs to.
 * </p>
 * This class is immutable—any transformation (like movement) produces a new Tile instance.
 */
public class Tile extends AbstractResource {

    /**
     * JSON parser for converting between {@code Tile} objects and their JSON representation.
     */
    public static final ResourceJsonParser<Tile> PARSER = new ResourceJsonParser<>(Tile::create)
            .addIntNotNull("id", Tile::getId)
            .addIntNotNull("width", Tile::getWidth)
            .addIntNotNull("height", Tile::getHeight)
            .addIntNotNull("x", Tile::getX)
            .addIntNotNull("y", Tile::getY)
            .addBooleanNotNull("winning", Tile::isWinning)
            .addIntNotNull("boardId", Tile::getBoardId);

    /**
     * The unique identifier for the tile.
     */
    private final Integer id;

    /**
     * The width of the tile in board grid units.
     */
    private final int width;

    /**
     * The width of the tile in board grid units.
     */
    private final int height;

    /**
     * The x-coordinate of the tile's top-left corner on the board.
     */
    private final int x;

    /**
     * The y-coordinate of the tile's top-left corner on the board.
     */
    private final int y;

    /**
     * Whether this tile is the winning tile.
     */
    private final boolean winning;

    /**
     * The ID of the board match this tile belongs to.
     */
    private final Integer boardId;

    /**
     * Constructs a new {@code Tile} instance.
     *
     * @param id      the unique identifier of the tile
     * @param width   the width of the tile
     * @param height  the height of the tile
     * @param x       the x-coordinate of the tile's top-left corner
     * @param y       the y-coordinate of the tile's top-left corner
     * @param winning {@code true} if this is the winning tile, {@code false} otherwise
     * @param boardId the ID of the board match this tile belongs to
     */
    public Tile(Integer id, int width, int height, int x, int y, boolean winning, Integer boardId) {
        this.id = id;
        this.width = width;
        this.height = height;
        this.x = x;
        this.y = y;
        this.winning = winning;
        this.boardId = boardId;
    }

    /**
     * Factory method used during JSON deserialization to create a Tile object.
     *
     * @param json the parsed JSON input
     * @return a new {@code Tile} instance
     */
    private static Tile create(ParsedJson json) {
        return new Tile(
                json.get("id"),
                json.get("width"),
                json.get("height"),
                json.get("x"),
                json.get("y"),
                json.get("winning"),
                json.get("boardMatchId")
        );
    }

    /**
     * Gets the board match ID this tile belongs to.
     *
     * @return the board match ID
     */
    public int getBoardId() {
        return boardId;
    }

    /**
     * Gets the unique ID of the tile.
     *
     * @return the tile ID
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the width of the tile.
     *
     * @return the width
     */
    public int getWidth() {
        return width;
    }

    /**
     * Gets the height of the tile.
     *
     * @return the height
     */
    public int getHeight() {
        return height;
    }

    /**
     * Gets the x-coordinate of the tile.
     *
     * @return the x-coordinate
     */
    public int getX() {
        return x;
    }

    /**
     * Gets the y-coordinate of the tile.
     *
     * @return the y-coordinate
     */
    public int getY() {
        return y;
    }

    /**
     * Indicates whether this tile is the winning tile.
     *
     * @return {@code true} if it is the winning tile, {@code false} otherwise
     */
    public boolean isWinning() {
        return winning;
    }

    /**
     * Moves this tile one step in the specified direction, returning a new {@code Tile} instance
     * with updated coordinates.
     *
     * @param direction the direction in which to move
     * @return a new {@code Tile} with updated position
     */
    public Tile move(Direction direction) {
        return new Tile(id, width, height, x + direction.getX(), y + direction.getY(), winning, boardId);
    }

    /**
     * Verifica se questo tile si sovrappone con il tile specificato.
     *
     * <p>
     * Due tile sono considerati sovrapposti se le loro aree si intersecano.
     * In particolare, il metodo controlla che:
     * <ul>
     *   <li>Il bordo sinistro di questo tile sia minore del bordo destro del tile specificato,</li>
     *   <li>Il bordo sinistro del tile specificato sia minore del bordo destro di questo tile,</li>
     *   <li>Il bordo superiore di questo tile sia minore del bordo inferiore del tile specificato,</li>
     *   <li>Il bordo superiore del tile specificato sia minore del bordo inferiore di questo tile.</li>
     * </ul>
     * Le coordinate sono basate sull'angolo superiore sinistro.
     * </p>
     *
     * @param tile il tile da confrontare con questo tile
     * @return {@code true} se i due tile si sovrappongono, {@code false} altrimenti
     */
    public boolean areOverlapping(Tile tile) {
        return this.x < tile.getX() + tile.getWidth() &&
                tile.getX() < this.x + this.width &&
                this.y < tile.getY() + tile.getHeight() &&
                tile.getY() < this.y + this.height;
    }


    /**
     * Serializes the tile object to JSON format.
     *
     * @param out the OutputStream to write the JSON to
     * @throws IOException if an error occurs during the JSON writing process
     */
    @Override
    public void writeJSON(OutputStream out) throws IOException {
        try (JsonGenerator jg = JSON_FACTORY.createGenerator(out)) {
            PARSER.toJson(this, jg);
            jg.flush();
        } catch (IOException e) {
            throw new IOException("Error while writing Tile to JSON", e);
        }
    }

    public TileConfig toConfig() {
        return new TileConfig(
                width,
                height,
                x,
                y,
                winning
        );
    }
}
