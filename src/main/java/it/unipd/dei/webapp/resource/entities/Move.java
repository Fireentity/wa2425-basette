package it.unipd.dei.webapp.resource.entities;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import it.unipd.dei.webapp.game.Direction;
import it.unipd.dei.webapp.parser.ParsedJson;
import it.unipd.dei.webapp.parser.ResourceJsonParser;
import it.unipd.dei.webapp.resource.AbstractResource;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Represents a move made during a Klotski match.
 * <p>
 * A move is associated with a specific tile (by ID), a direction (as a short code),
 * and the match ID it belongs to.
 * </p>
 * This class is immutable and serializable to/from JSON.
 */
public class Move extends AbstractResource {

    /**
     * JSON parser used for serializing and deserializing {@code Move} instances.
     */
    public static final ResourceJsonParser<Move> PARSER = new ResourceJsonParser<>(Move::create)
            .addIntNotNull("id", Move::getId)
            .addIntNotNull("tileId", Move::getTileId)
            .addIntNotNull("matchId", Move::getMatchId)
            .addEnumNotNull("direction", Direction.class, Move::getDirection);

    /**
     * The direction of the move, represented as a short integer, to facilitate writing it in database
     * Typically mapped using {@code Direction.fromCode()}.
     */
    private final Direction direction;

    /**
     * The ID of the tile that was moved.
     */
    private final int tileId;

    /**
     * The ID of the match in which the move was made.
     */
    private final int matchId;

    private final int id;

    /**
     * Constructs a {@code Move} with the given direction, tile ID, and match ID.
     *
     * @param direction the direction of the move, as a short (e.g., 1 = RIGHT)
     * @param tileId    the ID of the tile being moved
     * @param matchId   the ID of the match the move is part of
     */
    public Move(Direction direction, int tileId, int matchId, int id) {
        this.direction = direction;
        this.tileId = tileId;
        this.matchId = matchId;
        this.id = id;
    }

    /**
     * Creates a {@code Move} instance from parsed JSON.
     *
     * @param json the parsed JSON input
     * @return a new {@code Move} instance
     */
    private static Move create(ParsedJson json) {
        return new Move(
                json.get("direction"),
                json.get("tileId"),
                json.get("matchId"),
                json.get("id")
        );
    }

    /**
     * Returns the direction of the move.
     *
     * @return the direction code (short integer)
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Returns the ID of the tile that was moved.
     *
     * @return the tile ID
     */
    public int getTileId() {
        return tileId;
    }

    /**
     * Returns the ID of the match the move is part of.
     *
     * @return the match ID
     */
    public int getMatchId() {
        return matchId;
    }

    public int getId() {
        return id;
    }

    /**
     * Deserializes a {@code Move} object from a JSON input stream.
     *
     * @param in the input stream containing JSON data
     * @return a {@code Move} object parsed from the input
     * @throws IOException if the JSON cannot be read
     */
    public static Move fromJSON(final InputStream in) throws IOException {
        try (JsonParser parser = JSON_FACTORY.createParser(in)) {
            return PARSER.fromJson(parser);
        }
    }

    /**
     * Serializes this {@code Move} instance to JSON and writes it to an output stream.
     *
     * @param out the output stream to write to
     * @throws IOException if writing fails
     */
    @Override
    protected void writeJSON(OutputStream out) throws IOException {
        try(JsonGenerator generator = JSON_FACTORY.createGenerator(out)) {
            PARSER.toJson(this, generator);
            generator.flush();
        }
    }
}
