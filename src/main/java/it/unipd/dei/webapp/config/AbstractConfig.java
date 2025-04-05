package it.unipd.dei.webapp.config;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.message.StringFormatterMessageFactory;

/**
 * A base configuration class providing shared resources and utilities for configuration-related classes.
 * <p>
 * This abstract class is extended by configuration classes such as {@link BoardConfig},
 * {@link TileConfig}, and {@link BoardMapConfig}.
 * </p>
 * <p>
 * It sets up a shared {@link JsonFactory} for handling JSON parsing and generation,
 * and a {@link Logger} for consistent logging across configuration components.
 * </p>
 */
public abstract class AbstractConfig {


    /**
     * The JSON factory used to create parsers and generators for JSON data.
     * <p>
     * Configured to prevent automatic closing of target and source streams.
     * </p>
     */
    protected static final JsonFactory JSON_FACTORY;

    // Static initializer block to configure the JSON factory
    static {
        JSON_FACTORY = new JsonFactory();
        JSON_FACTORY.disable(JsonGenerator.Feature.AUTO_CLOSE_TARGET);
        JSON_FACTORY.disable(JsonParser.Feature.AUTO_CLOSE_SOURCE);
    }

    /**
     * A LOGGER available for all the subclasses.
     */
    protected static final Logger LOGGER = LogManager.getLogger(AbstractConfig.class,
            StringFormatterMessageFactory.INSTANCE);
}
