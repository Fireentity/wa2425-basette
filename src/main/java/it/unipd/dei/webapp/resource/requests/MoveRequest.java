package it.unipd.dei.webapp.resource.requests;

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
 * Represents a request to move a tile in the Klotski game.
 * <p>
 * This object is typically sent from the client to the server as a JSON payload when
 * a player requests a tile movement during a match.
 * </p>
 * <p>
 * The request contains:
 * <ul>
 *     <li>{@link Direction} – direction in which the tile should be moved</li>
 *     <li>tile ID – the tile being moved</li>
 *     <li>match ID – the match in which the move is taking place</li>
 * </ul>
 * </p>
 */
public class MoveRequest extends AbstractResource {

    /**
     * JSON parser for creating and serializing {@code MoveRequest} objects.
     */
    public static final ResourceJsonParser<MoveRequest> PARSER = new ResourceJsonParser<>(MoveRequest::create)
            .addEnum("direction", Direction.class, MoveRequest::getDirection)
            .addInt("tileId", MoveRequest::getTileId)
            .addInt("matchId", MoveRequest::getMatchId);

    /**
     * The direction in which the tile should be moved.
     */
    private final Direction direction;

    /**
     * The ID of the tile to be moved.
     */
    private final int tileId;

    /**
     * The ID of the match in which the move is being performed.
     */
    private final int matchId;


    /**
     * Constructs a new {@code MoveRequest} instance.
     *
     * @param direction the direction of movement
     * @param tileId    the ID of the tile to move
     * @param matchId   the match ID the move belongs to
     */
    public MoveRequest(Direction direction, int tileId, int matchId) {
        this.direction = direction;
        this.tileId = tileId;
        this.matchId = matchId;
    }

    /**
     * Creates a {@code MoveRequest} object from parsed JSON.
     *
     * @param json the parsed JSON object
     * @return a new {@code MoveRequest}
     */
    private static MoveRequest create(ParsedJson json) {
        return new MoveRequest(
                json.get("direction"),
                json.get("tileId"),
                json.get("matchId")
        );
    }

    /**
     * Gets the direction of the move.
     *
     * @return the direction as a {@link Direction} enum
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Gets the ID of the tile to be moved.
     *
     * @return the tile ID
     */
    public int getTileId() {
        return tileId;
    }

    /**
     * Gets the ID of the match in which the move is being made.
     *
     * @return the match ID
     */
    public int getMatchId() {
        return matchId;
    }

    /**
     * Deserializes a {@code MoveRequest} from JSON input.
     *
     * @param in the input stream containing JSON
     * @return the parsed {@code MoveRequest}
     * @throws IOException if reading fails
     */
    public static MoveRequest fromJSON(InputStream in) throws IOException {
        try (JsonParser parser = JSON_FACTORY.createParser(in)) {
            return PARSER.fromJson(parser);
        }
    }

    /**
     * Serializes this {@code MoveRequest} to JSON.
     *
     * @param out the output stream to write to
     * @throws IOException if serialization fails
     */
    @Override
    protected void writeJSON(OutputStream out) throws IOException {
        try (JsonGenerator generator = JSON_FACTORY.createGenerator(out)) {
            PARSER.toJson(this, generator);
        }
    }
}
