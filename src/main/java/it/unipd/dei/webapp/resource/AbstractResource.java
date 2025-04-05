package it.unipd.dei.webapp.resource;


import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import it.unipd.dei.webapp.config.AbstractConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.message.StringFormatterMessageFactory;

import java.io.IOException;
import java.io.OutputStream;

/**
 * An abstract base class for all resource representations in the application.
 * <p>
 * It implements the {@link Resource} interface and provides a standardized way of
 * converting any extending class into its JSON format using a JSON factory.
 * Subclasses must implement the {@link #writeJSON(OutputStream)} method.
 * </p>
 *
 * <p>
 * A shared logger and JSON factory are available to subclasses.
 * </p>
 */
public abstract class AbstractResource implements Resource {
    /**
     * A LOGGER available for all the subclasses.
     */
    protected static final Logger LOGGER = LogManager.getLogger(AbstractConfig.class,
            StringFormatterMessageFactory.INSTANCE);

    /**
     * The JSON factory to be used for creating JSON parsers and generators.
     */
    protected static final JsonFactory JSON_FACTORY;

    // Static block to configure the JSON factory on class loading
    static {
        JSON_FACTORY = new JsonFactory();
        JSON_FACTORY.disable(JsonGenerator.Feature.AUTO_CLOSE_TARGET);
        JSON_FACTORY.disable(JsonParser.Feature.AUTO_CLOSE_SOURCE);

        LOGGER.debug("JSON factory successfully setup.");
    }

    /**
     * Serializes this resource into a JSON representation and writes it to the given output stream.
     * <p>
     * This method provides error handling and delegates the actual JSON generation
     * to the abstract {@code writeJSON} method that subclasses must implement.
     * </p>
     *
     * @param out the {@link OutputStream} to write the JSON data to
     * @throws IOException if the output stream is null or if serialization fails
     */
    @Override
    public void toJSON(final OutputStream out) throws IOException {
        if(out == null) {
            LOGGER.error("The output stream cannot be null.");
            throw new IOException("The output stream cannot be null.");
        }

        try {
            // delegates writing to subclsses
            writeJSON(out);
        } catch(Exception e) {
            LOGGER.error("Unable to serialize the resource to JSON.", e);
            throw new IOException("Unable to serialize the resource to JSON.", e);
        }

    }

    /**
     * Performs the actual writing of JSON.
     *
     * Subclasses have to implement this method to provide the actual logic needed for representing the {@code
     * Resource} to JSON.
     *
     * @param out the stream to which the JSON representation of the {@code Resource} has to be written.
     * @throws Exception if something goes wrong during writing.
     */
    protected abstract void writeJSON(OutputStream out) throws IOException;
}