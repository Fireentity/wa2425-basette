package it.unipd.dei.webapp.parser.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import it.unipd.dei.webapp.parser.FieldSerializer;
import it.unipd.dei.webapp.parser.JsonSerializer;

import java.io.IOException;
import java.util.function.Function;

/**
 * A field serializer for serializing nested (non-primitive) objects as part of a larger JSON object.
 * <p>
 * This class is used when an object field itself should be serialized using a separate
 * {@link JsonSerializer} for the nested type.
 * </p>
 *
 * @param <T> the type of the parent object containing the field.
 * @param <V> the type of the nested object to be serialized.
 */
public class ObjectSerializer<T,V> implements FieldSerializer<T> {

    /**
     * The name of the field as it should appear in the resulting JSON.
     */
    private final String fieldName;

    /**
     * The serializer used to serialize the nested object.
     */
    private final JsonSerializer<V> serializer;

    /**
     * A function to extract the nested object from the parent instance.
     */
    private final Function<T, V> fieldSupplier;

    /**
     * Constructs a new {@code ObjectSerializer}.
     *
     * @param fieldName     the name of the field in the JSON output.
     * @param serializer    the serializer responsible for serializing the nested object.
     * @param fieldSupplier a function to extract the nested object from the parent instance.
     */
    public ObjectSerializer(String fieldName, JsonSerializer<V> serializer, Function<T, V> fieldSupplier) {
        this.fieldName = fieldName;
        this.serializer = serializer;
        this.fieldSupplier = fieldSupplier;
    }

    /**
     * Serializes the nested object field of the parent instance into JSON using the configured serializer.
     *
     * @param instance      the parent object instance.
     * @param jsonGenerator the JSON generator used to write the output.
     * @throws IOException if an I/O error occurs during writing.
     */
    @Override
    public void serialize(T instance, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeFieldName(fieldName);
        serializer.toJson(fieldSupplier.apply(instance), jsonGenerator);
    }
}
