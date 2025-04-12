package it.unipd.dei.webapp.parser.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import it.unipd.dei.webapp.parser.FieldSerializer;

import java.io.IOException;
import java.util.function.Function;

/**
 * A serializer for enum fields in a JSON object.
 * <p>
 * This class extracts an enum value from an object of type {@code T}, converts it to a string
 * using {@code toString()}, and writes it as a JSON string field using the provided {@code fieldName}.
 * </p>
 *
 * @param <T> the type of the object containing the enum field.
 * @param <E> the enum type.
 */
public class EnumSerializer<T, E extends Enum<E>> implements FieldSerializer<T> {
    /**
     * The name of the field as it should appear in the resulting JSON.
     */
    private final String fieldName;
    /**
     * A function that extracts the enum value from an instance of {@code T}.
     */
    private final Function<T, E> fieldSupplier;

    /**
     * Constructs a new {@code EnumSerializer}.
     *
     * @param fieldName     the name of the field in the resulting JSON.
     * @param fieldSupplier a function that retrieves the enum value from the object.
     */
    public EnumSerializer(String fieldName, Function<T, E> fieldSupplier) {
        this.fieldName = fieldName;
        this.fieldSupplier = fieldSupplier;
    }

    /**
     * Serializes the enum field by writing its name (via {@code toString()}) as a JSON string.
     *
     * @param instance      the object containing the enum field.
     * @param jsonGenerator the JSON generator used to write the output.
     * @throws IOException if an I/O error occurs during writing.
     */
    @Override
    public void serialize(T instance, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeStringField(fieldName, fieldSupplier.apply(instance).toString());
    }
}
