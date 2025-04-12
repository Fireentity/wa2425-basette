package it.unipd.dei.webapp.parser;

import com.fasterxml.jackson.core.JsonParser;
import it.unipd.dei.webapp.parser.validator.Validator;

import java.io.IOException;

/**
 * Represents the deserialization logic for a single JSON field.
 * <p>
 * A {@code FieldDeserializer} reads a value from a {@link JsonParser} and converts it into a Java object.
 * It may perform validation and report errors using the provided {@code errorConsumer}.
 * </p>
 *
 * <p>
 * This interface is typically used in custom JSON deserialization frameworks where individual fields
 * are parsed and validated separately before being assembled into a complete object.
 * </p>
 */
public interface FieldDeserializer {
    /**
     * Deserializes a field value from the given JSON parser.
     *
     * @param jsonParser    the JSON parser positioned at the value to deserialize.
     * @return the deserialized Java object, or {@code null} if deserialization failed.
     * @throws IOException if an I/O error occurs during parsing.
     */
    Object fromJson(JsonParser jsonParser) throws IOException;

    Validator getValidator();
}
