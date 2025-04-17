package it.unipd.dei.webapp.parser;

import com.fasterxml.jackson.core.JsonGenerator;

import java.io.IOException;

/**
 * Functional interface representing a serializer for a specific field of an object.
 * <p>
 * A {@code FieldSerializer} is responsible for writing a single field from an object of type {@code T}
 * to a {@link JsonGenerator}, typically as part of JSON object construction.
 * </p>
 *
 * @param <T> the type of the object being serialized.
 */
@FunctionalInterface
public interface FieldSerializer<T> {
    /**
     * Serializes a specific field from the given object instance into JSON using the provided generator.
     *
     * @param instance      the object containing the field to serialize.
     * @param jsonGenerator the Jackson {@code JsonGenerator} used to write the JSON output.
     * @throws IOException if an error occurs while writing to the output.
     */
    void serialize(T instance, JsonGenerator jsonGenerator) throws IOException;
}
