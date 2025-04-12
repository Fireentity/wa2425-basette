package it.unipd.dei.webapp.parser.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import it.unipd.dei.webapp.parser.FieldSerializer;
import it.unipd.dei.webapp.parser.JsonSerializer;

import java.io.IOException;
import java.util.Map;
import java.util.function.Function;


/**
 * A serializer for a map of nested objects, where each key-value pair is written
 * as a property in a JSON object.
 * <p>
 * This class writes a JSON field whose value is a JSON object. Each entry in the map is written
 * as a key-value pair where the key is a {@code String} and the value is serialized using
 * a nested {@link JsonSerializer}.
 * </p>
 *
 * @param <T> the type of the parent object containing the map.
 * @param <V> the type of the values in the map.
 */
public class ObjectMapSerializer<T, V> implements FieldSerializer<T> {

    /**
     * The name of the JSON field to write.
     */
    private final String fieldName;

    /**
     * A function that extracts the map from an instance of {@code T}.
     */
    private final Function<T, Map<String, V>> fieldSupplier;

    /**
     * The serializer used to serialize the values in the map.
     */
    private final JsonSerializer<V> serializer;

    /**
     * Constructs a new {@code ObjectMapSerializer}.
     *
     * @param fieldName     the name of the field in the resulting JSON.
     * @param deserializer  the serializer used for each value in the map.
     * @param fieldSupplier a function that extracts the map from the object.
     */
    public ObjectMapSerializer(
            String fieldName,
            JsonSerializer<V> deserializer,
            Function<T, Map<String, V>> fieldSupplier
    ) {
        this.fieldName = fieldName;
        this.fieldSupplier = fieldSupplier;
        this.serializer = deserializer;
    }

    /**
     * Serializes the map into a JSON object, writing each entry as a field using the nested serializer.
     *
     * @param instance      the object containing the map.
     * @param jsonGenerator the JSON generator used to write the output.
     * @throws IOException if an I/O error occurs during serialization.
     */
    @Override
    public void serialize(T instance, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeObjectFieldStart(fieldName);
        for (Map.Entry<String, V> entry : fieldSupplier.apply(instance).entrySet()) {
            jsonGenerator.writeFieldName(entry.getKey());
            serializer.toJson(entry.getValue(), jsonGenerator);
        }
        jsonGenerator.writeEndObject();
    }
}
