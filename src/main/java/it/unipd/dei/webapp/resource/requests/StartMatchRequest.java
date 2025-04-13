package it.unipd.dei.webapp.resource.requests;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import it.unipd.dei.webapp.parser.ParsedJson;
import it.unipd.dei.webapp.parser.ResourceJsonParser;
import it.unipd.dei.webapp.resource.AbstractResource;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.function.Consumer;

/**
 * Represents a client request to start a new Klotski match.
 * <p>
 * This class encapsulates the initial board configuration requested by the client.
 * It is used in REST APIs to receive configuration preferences for a new game session.
 * </p>
 */
public class StartMatchRequest extends AbstractResource {

    /**
     * JSON parser used for converting between {@code StartMatchRequest} and JSON.
     */
    public static final ResourceJsonParser<StartMatchRequest> PARSER = new ResourceJsonParser<>(StartMatchRequest::create)
            .addStringNotNull("configuration", StartMatchRequest::getConfiguration);

    /**
     * The name of the board configuration to be used for this match.
     */
    private final String configuration;

    /**
     * Constructs a new {@code StartMatchRequest} with the given configuration.
     *
     * @param configuration the board configuration name
     */
    public StartMatchRequest(String configuration) {
        this.configuration = configuration;
    }


    /**
     * Factory method used by the JSON parser to create a {@code StartMatchRequest}.
     *
     * @param json the parsed JSON object
     * @return a new {@code StartMatchRequest} instance
     */
    private static StartMatchRequest create(ParsedJson json) {
        return new StartMatchRequest(
                json.get("configuration")
        );
    }

    /**
     * Gets the configuration name specified in the request.
     *
     * @return the configuration string
     */
    public String getConfiguration() {
        return configuration;
    }

    /**
     * Deserializes a {@code StartMatchRequest} from an input stream containing JSON.
     *
     * @param in the input stream
     * @return the parsed {@code StartMatchRequest}
     * @throws IOException if reading or parsing fails
     */
    public static StartMatchRequest fromJSON(Consumer<String> errorConsumer, InputStream in) throws IOException {
        try (JsonParser parser = JSON_FACTORY.createParser(in)) {
            return PARSER.fromJson(parser);
        }
    }

    /**
     * Serializes this {@code StartMatchRequest} to JSON and writes it to the given output stream.
     *
     * @param out the output stream to write JSON to
     * @throws IOException if serialization fails
     */
    @Override
    protected void writeJSON(OutputStream out) throws IOException {
        try (JsonGenerator generator = JSON_FACTORY.createGenerator(out)) {
            PARSER.toJson(this, generator);
        }
    }
}
