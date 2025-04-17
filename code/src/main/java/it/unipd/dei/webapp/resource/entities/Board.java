package it.unipd.dei.webapp.resource.entities;

import com.fasterxml.jackson.core.JsonGenerator;
import it.unipd.dei.webapp.parser.ParsedJson;
import it.unipd.dei.webapp.parser.ResourceJsonParser;
import it.unipd.dei.webapp.resource.AbstractResource;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Represents the state of a Klotski game board, including its dimensions, exit point, and tile layout.
 * <p>
 * The board contains information about its dimensions and the coordinates of the exit point that determines a win.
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
            .addIntNotNull("id", Board::getId)
            .addIntNotNull("width", Board::getWidth)
            .addIntNotNull("height", Board::getHeight)
            .addIntNotNull("exitX", Board::getExitX)
            .addIntNotNull("exitY", Board::getExitY);

    private final int id;
    private final int width;
    private final int height;
    private final int exitX;
    private final int exitY;

    /**
     *
     * @param width     the board's width
     * @param height    the board's height
     * @param exitX     x-coordinate of the exit
     * @param exitY     y-coordinate of the exit
     */
    public Board(int id, int width, int height, int exitX, int exitY) {
        this.id = id;
        this.width = width;
        this.height = height;
        this.exitX = exitX;
        this.exitY = exitY;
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
                json.get("exitY")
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
            jg.flush();
        } catch (IOException e) {
            throw new IOException("Error while writing Board to JSON", e);
        }
    }
}
