package it.unipd.dei.webapp.resource.entities;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import it.unipd.dei.webapp.parser.ParsedJson;
import it.unipd.dei.webapp.parser.ResourceJsonParser;
import it.unipd.dei.webapp.resource.AbstractResource;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

/**
 * A data structure used to encapsulate all replayable information for a Klotski match.
 * <p>
 * This includes both the full current state of the board and the complete list of
 * {@link Move} objects representing all movements made during the match.
 * </p>
 * The class supports JSON parsing and serialization for API communication.
 */
public class ReplayData extends AbstractResource {

    /**
     * JSON parser used for serializing/deserializing {@code ReplayData} objects.
     */
    private static final ResourceJsonParser<ReplayData> PARSER = new ResourceJsonParser<>(ReplayData::create)
            .addList("moves", Move.PARSER, ReplayData::getMoves);

    /**
     * The final or current board state to be replayed.
     */
    private final Board board;

    /**
     * List of moves performed in the match, in the order they occurred.
     */
    private final List<Move> moves;

    /**
     * Constructs a new {@code ReplayData} instance with the given board and move list.
     *
     * @param board the current state of the board
     * @param moves the ordered list of moves made during the match
     */
    public ReplayData(Board board, List<Move> moves) {
        this.board = board;
        this.moves = moves;
    }

    /**
     * Returns the board associated with this replay data.
     *
     * @return a {@link Board} object
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Returns the ordered list of moves associated with the match.
     *
     * @return a list of {@link Move} objects
     */
    public List<Move> getMoves() {
        return moves;
    }

    /**
     * Factory method used by the JSON parser to create a {@code ReplayData} instance.
     *
     * @param parsedJson parsed input from JSON
     * @return a new {@code ReplayData} object
     */
    private static ReplayData create(ParsedJson parsedJson) {
        return new ReplayData(
                parsedJson.get("board"),
                parsedJson.get("moves")
        );
    }

    /**
     * Parses a {@code ReplayData} object from an input stream containing JSON.
     *
     * @param inputStream the input stream containing JSON
     * @return a parsed {@code ReplayData} object
     * @throws IOException if parsing fails
     */
    public static ReplayData fromJson(InputStream inputStream) throws IOException {
        JsonParser parser = JSON_FACTORY.createParser(inputStream);
        return PARSER.fromJson(parser);
    }

    /**
     * Writes this {@code ReplayData} object as JSON to the given output stream.
     *
     * @param out the output stream to write to
     * @throws IOException if writing fails
     */
    @Override
    protected void writeJSON(OutputStream out) throws IOException {
        try (JsonGenerator generator = JSON_FACTORY.createGenerator(out)) {
            PARSER.toJson(this, generator);
        }
    }
}