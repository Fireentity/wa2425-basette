package it.unipd.dei.webapp.resource.entities;

import com.fasterxml.jackson.core.JsonGenerator;
import it.unipd.dei.webapp.parser.ParsedJson;
import it.unipd.dei.webapp.parser.ResourceJsonParser;
import it.unipd.dei.webapp.resource.AbstractResource;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Represents a single Klotski game match played by a user.
 * <p>
 * A match contains:
 * <ul>
 *     <li>A unique ID</li>
 *     <li>The user who initiated it</li>
 *     <li>A creation timestamp</li>
 *     <li>A flag indicating whether the match has been finished</li>
 *     <li>The initial board layout at the start of the match</li>
 *     <li>The current state of the board</li>
 * </ul>
 * This class also supports serialization/deserialization from JSON.
 */
public class Match extends AbstractResource {

    /**
     * JSON parser for {@code Match} objects.
     */
    public static final ResourceJsonParser<Match> PARSER = new ResourceJsonParser<>(Match::create)
            .addIntNotNull("id",Match::getId)
            .addLongNotNull("createdAt", Match::getCreatedAt)
            .addBooleanNotNull("finished", Match::isFinished)
            .addIntNotNull("userId", Match::getUserId)
            .addIntNotNull("initialBoardId", Match::getInitialBoardId)
            .addIntNotNull("boardId", Match::getBoardId);

    /**
     * Unique identifier of the match.
     */
    private final int id;

    /**
     * Timestamp indicating when the match was created.
     */
    private final long createdAt;

    /**
     * Indicates whether the match has been completed.
     */
    private final boolean finished;

    /**
     * ID of the user who owns the match.
     */
    private final int userId;

    private final int initialBoardId;

    private final int boardId;

    public Match(int id, long createdAt, boolean finished, int userId, int initialBoardId, int boardId) {
        this.id = id;
        this.createdAt = createdAt;
        this.finished = finished;
        this.userId = userId;
        this.initialBoardId = initialBoardId;
        this.boardId = boardId;
    }

    private static Match create(ParsedJson json) {
        return new Match(
                json.get("id"),
                json.get("createdAt"),
                json.get("finished"),
                json.get("userId"),
                json.get("initialBoardId"),
                json.get("boardId")
        );
    }

    /**
     * Returns the match ID.
     *
     * @return the match's unique identifier
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the timestamp of match creation.
     *
     * @return a Unix timestamp (in milliseconds)
     */
    public long getCreatedAt() {
        return createdAt;
    }

    /**
     * Returns whether the match is finished.
     *
     * @return {@code true} if the match is complete, otherwise {@code false}
     */
    public boolean isFinished() {
        return finished;
    }

    public int getUserId() {
        return userId;
    }

    public int getInitialBoardId() {
        return initialBoardId;
    }

    public int getBoardId() {
        return boardId;
    }

    /**
     * Serializes this match to JSON and writes it to the provided output stream.
     *
     * @param out the {@link OutputStream} to write JSON to
     * @throws IOException if serialization fails
     */
    @Override
    public void writeJSON(OutputStream out) throws IOException {
        try (JsonGenerator generator = JSON_FACTORY.createGenerator(out)) {
            PARSER.toJson(this, generator);
            generator.flush();
        }
    }
}
