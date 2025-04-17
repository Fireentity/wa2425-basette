package it.unipd.dei.webapp.parser.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import it.unipd.dei.webapp.parser.FieldSerializer;

import java.io.IOException;
import java.util.function.Function;

/**
 * A utility serializer for primitive fields (e.g., string, int, long, boolean) within an object.
 * <p>
 * This class wraps a {@link FieldSerializer} and delegates to Jackson's {@link JsonGenerator}
 * to write primitive fields with their corresponding field names.
 * </p>
 *
 * @param <T> the type of the object being serialized.
 */
public class PrimitiveSerializer<T> implements FieldSerializer<T> {

    /**
     * Internal delegate responsible for serializing the primitive field.
     */
    private final FieldSerializer<T> primitiveSerializer;

    /**
     * Creates a serializer for a {@code String} field.
     *
     * @param fieldName     the name of the field in the resulting JSON.
     * @param fieldSupplier a function to extract the string value from the object.
     * @param <T>           the object type.
     * @return a {@code PrimitiveSerializer} instance for the string field.
     */
    public static <T> PrimitiveSerializer<T> stringSerializer(String fieldName, Function<T, String> fieldSupplier) {
        return new PrimitiveSerializer<>(
                (instance, generator) -> generator.writeStringField(fieldName, fieldSupplier.apply(instance))
        );
    }

    /**
     * Creates a serializer for an {@code int} field.
     *
     * @param fieldName     the name of the field in the resulting JSON.
     * @param fieldSupplier a function to extract the integer value from the object.
     * @param <T>           the object type.
     * @return a {@code PrimitiveSerializer} instance for the integer field.
     */
    public static <T> PrimitiveSerializer<T> intSerializer(String fieldName, Function<T, Integer> fieldSupplier) {
        return new PrimitiveSerializer<>(
                (instance, generator) -> generator.writeNumberField(fieldName, fieldSupplier.apply(instance))
        );
    }

    /**
     * Creates a serializer for a {@code long} field.
     *
     * @param fieldName     the name of the field in the resulting JSON.
     * @param fieldSupplier a function to extract the long value from the object.
     * @param <T>           the object type.
     * @return a {@code PrimitiveSerializer} instance for the long field.
     */
    public static <T> PrimitiveSerializer<T> longSerializer(String fieldName, Function<T, Long> fieldSupplier) {
        return new PrimitiveSerializer<>(
                (instance, generator) -> generator.writeNumberField(fieldName, fieldSupplier.apply(instance))
        );
    }

    /**
     * Creates a serializer for a {@code boolean} field.
     *
     * @param fieldName     the name of the field in the resulting JSON.
     * @param fieldSupplier a function to extract the boolean value from the object.
     * @param <T>           the object type.
     * @return a {@code PrimitiveSerializer} instance for the boolean field.
     */
    public static <T> PrimitiveSerializer<T> booleanSerializer(String fieldName, Function<T, Boolean> fieldSupplier) {
        return new PrimitiveSerializer<>(
                (instance, generator) -> generator.writeBooleanField(fieldName, fieldSupplier.apply(instance))
        );
    }

    /**
     * Private constructor used by factory methods to wrap a primitive field serializer.
     *
     * @param primitiveSerializer a delegate serializer that writes the field to JSON.
     */
    private PrimitiveSerializer(FieldSerializer<T> primitiveSerializer) {
        this.primitiveSerializer = primitiveSerializer;
    }

    /**
     * Serializes a single primitive field from the given instance using the internal delegate.
     *
     * @param instance      the object to extract the field value from.
     * @param jsonGenerator the JSON generator used to write the field.
     * @throws IOException if an I/O error occurs during serialization.
     */
    @Override
    public void serialize(T instance, JsonGenerator jsonGenerator) throws IOException {
        primitiveSerializer.serialize(instance, jsonGenerator);
    }
}
