package it.unipd.dei.webapp.resource.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import it.unipd.dei.webapp.parser.ParsedJson;
import it.unipd.dei.webapp.parser.ResourceJsonParser;
import it.unipd.dei.webapp.resource.AbstractResource;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Represents a mapping of board configuration names to their corresponding {@link BoardConfig} objects.
 * <p>
 * This class is typically used to load a collection of named Klotski board layouts from a JSON file,
 * and serves as a lookup utility when creating new matches based on user-selected configurations.
 * </p>
 */
public class BoardMapConfig extends AbstractResource {

    /**
     * A JSON parser for deserializing a {@code BoardMapConfig} object.
     */
    public static final ResourceJsonParser<BoardMapConfig> PARSER = new ResourceJsonParser<>(BoardMapConfig::create)
            .addStringNotNull("defaultBoard", BoardMapConfig::getDefaultBoard)
            .addObjectMapNotNull("boards", BoardConfig.PARSER, BoardMapConfig::getBoards);

    private final String defaultBoard;

    /**
     * A map from configuration names to {@link BoardConfig} instances.
     */
    private final Map<String, BoardConfig> boards;

    /**
     * Constructs a new {@code BoardMapConfig} with the given board map.
     *
     * @param boards a mapping of board names to configurations
     */
    public BoardMapConfig(String defaultBoard, Map<String, BoardConfig> boards) {
        this.defaultBoard = defaultBoard;
        this.boards = boards;
    }

    /**
     * Loads a {@code BoardMapConfig} instance from a JSON {@link InputStream}.
     *
     * @param in the input stream containing JSON configuration
     * @return the parsed {@code BoardMapConfig}
     * @throws IOException if an I/O or parsing error occurs
     */
    public static BoardMapConfig fromJSON(InputStream in) throws IOException {
        try (JsonParser parser = JSON_FACTORY.createParser(in)) {
            return PARSER.fromJson(parser);
        }
    }

    /**
     * Factory method to create a {@code BoardMapConfig} from parsed JSON.
     *
     * @param json the parsed JSON input
     * @return a new {@code BoardMapConfig}
     */
    private static BoardMapConfig create(ParsedJson json) {
        return new BoardMapConfig(
                json.get("defaultBoard"),
                json.get("boards")
        );
    }

    /**
     * Gets the map of all loaded board configurations.
     *
     * @return a map of board names to {@link BoardConfig} objects
     */
    private Map<String, BoardConfig> getBoards() {
        return boards;
    }

    public List<String> getConfigurationNames() {
        return new ArrayList<>(boards.keySet());
    }

    public String getDefaultBoard() {
        return defaultBoard;
    }

    /**
     * Retrieves the configuration for a given board name, if it exists.
     *
     * @param boardName the name of the board
     * @return an {@link Optional} containing the configuration, or empty if not found
     */
    public Optional<BoardConfig> getBoard(String boardName) {
        return Optional.ofNullable(boards.get(boardName));
    }

    /**
     * Retrieves the first configuration, if it exists.
     *
     * @return an {@link Optional} containing the configuration, or empty if not found
     */
    public Optional<BoardConfig> getFirstBoard() {
        return boards.values().stream().findFirst();
    }

    @Override
    protected void writeJSON(OutputStream out) throws IOException {
        try (JsonGenerator generator = JSON_FACTORY.createGenerator(out)) {
            PARSER.toJson(this,generator);
            generator.flush();
        }
    }
}
