package it.unipd.dei.webapp.parser.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import it.unipd.dei.webapp.parser.FieldSerializer;
import it.unipd.dei.webapp.util.CheckedBiConsumer;

import java.io.IOException;
import java.util.List;
import java.util.function.Function;

public class PrimitiveListSerializer<T, V> implements FieldSerializer<T> {
    private final String fieldName;
    private final Function<T, List<V>> fieldSupplier;
    private final CheckedBiConsumer<JsonGenerator, V, IOException> valueWriter;

    public static <T> PrimitiveListSerializer<T, String> stringSerializer(
            String fieldName,
            Function<T, List<String>> fieldSupplier
    ) {
        return new PrimitiveListSerializer<>(fieldName, fieldSupplier, JsonGenerator::writeString);
    }

    public static <T> PrimitiveListSerializer<T, Integer> intSerializer(
            String fieldName,
            Function<T, List<Integer>> fieldSupplier
    ) {
        return new PrimitiveListSerializer<>(fieldName, fieldSupplier, JsonGenerator::writeNumber);
    }

    public static <T> PrimitiveListSerializer<T, Boolean> booleanSerializer(
            String fieldName,
            Function<T, List<Boolean>> fieldSupplier
    ) {
        return new PrimitiveListSerializer<>(fieldName, fieldSupplier, JsonGenerator::writeBoolean);
    }

    private PrimitiveListSerializer(
            String fieldName,
            Function<T, List<V>> fieldSupplier,
            CheckedBiConsumer<JsonGenerator, V, IOException> valueWriter) {
        this.fieldName = fieldName;
        this.fieldSupplier = fieldSupplier;
        this.valueWriter = valueWriter;
    }

    @Override
    public void serialize(T instance, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeArrayFieldStart(fieldName);
        fieldSupplier.apply(instance);
        for (V entry : fieldSupplier.apply(instance)) {
            valueWriter.accept(jsonGenerator, entry);
        }
        jsonGenerator.writeEndArray();
    }
}
