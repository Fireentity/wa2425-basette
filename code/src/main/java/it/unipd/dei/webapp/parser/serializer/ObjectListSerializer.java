package it.unipd.dei.webapp.parser.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import it.unipd.dei.webapp.parser.FieldSerializer;
import it.unipd.dei.webapp.parser.JsonSerializer;

import java.io.IOException;
import java.util.List;
import java.util.function.Function;

/**
 * A serializer for lists of nested objects within a JSON structure.
 * <p>
 * This class writes a named JSON array field, and uses a nested {@link JsonSerializer}
 * to serialize each element of the list individually.
 * </p>
 *
 * @param <T> the type of the parent object containing the list.
 * @param <V> the type of the objects within the list.
 */
public class ObjectListSerializer<T,V> implements FieldSerializer<T> {

    /**
     * The name of the field as it should appear in the JSON output.
     */
    private final String fieldName;
    /**
     * A function to extract the list of objects from the parent object.
     */
    private final Function<T, List<V>> fieldSupplier;

    /**
     * The serializer to use for serializing each element in the list.
     */
    private final JsonSerializer<V> serializer;

    /**
     * Constructs a new {@code ObjectListSerializer}.
     *
     * @param fieldName     the name of the JSON field to write.
     * @param fieldSupplier a function to extract the list of elements from the parent instance.
     * @param deserializer  the serializer used to convert each list element to JSON.
     */
    public ObjectListSerializer(
            String fieldName,
            Function<T, List<V>> fieldSupplier,
            JsonSerializer<V> deserializer) {
        this.fieldName = fieldName;
        this.fieldSupplier = fieldSupplier;
        this.serializer = deserializer;
    }


    /**
     * Serializes a list of objects into a JSON array field using the provided serializer.
     *
     * @param instance      the parent object containing the list field.
     * @param jsonGenerator the JSON generator used to write the output.
     * @throws IOException if an I/O error occurs during serialization.
     */
    @Override
    public void serialize(T instance, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeArrayFieldStart(fieldName);
        for (V entry : fieldSupplier.apply(instance)) {
            serializer.toJson(entry, jsonGenerator);
        }
        jsonGenerator.writeEndArray();
    }
}
