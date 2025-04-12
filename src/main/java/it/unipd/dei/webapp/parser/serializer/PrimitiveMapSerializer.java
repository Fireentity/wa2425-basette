package it.unipd.dei.webapp.parser.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import it.unipd.dei.webapp.parser.FieldSerializer;
import it.unipd.dei.webapp.util.CheckedBiConsumer;

import java.io.IOException;
import java.util.Map;
import java.util.function.Function;

public class PrimitiveMapSerializer<T, V> implements FieldSerializer<T> {
    private final String fieldName;
    private final Function<T, Map<String, V>> fieldSupplier;
    private final CheckedBiConsumer<JsonGenerator,V, IOException> valueWriter;

    public static <T> PrimitiveMapSerializer<T, String> stringSerializer(
            String fieldName,
            Function<T, Map<String, String>> fieldSupplier) {
        return new PrimitiveMapSerializer<>(fieldName, fieldSupplier, JsonGenerator::writeString);
    }

    public static <T> PrimitiveMapSerializer<T, Integer> intSerializer(
            String fieldName,
            Function<T, Map<String, Integer>> fieldSupplier) {
        return new PrimitiveMapSerializer<>(fieldName, fieldSupplier, JsonGenerator::writeNumber);
    }

    public static <T> PrimitiveMapSerializer<T, Boolean> booleanSerializer(
            String fieldName,
            Function<T, Map<String, Boolean>> fieldSupplier) {
        return new PrimitiveMapSerializer<>(fieldName, fieldSupplier, JsonGenerator::writeBoolean);
    }

    private PrimitiveMapSerializer(
            String fieldName,
            Function<T, Map<String, V>> fieldSupplier,
            CheckedBiConsumer<JsonGenerator,V, IOException> valueWriter) {
        this.fieldName = fieldName;
        this.fieldSupplier = fieldSupplier;
        this.valueWriter = valueWriter;
    }

    @Override
    public void serialize(T instance, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeObjectFieldStart(fieldName);
        fieldSupplier.apply(instance);
        for (Map.Entry<String, V> entry : fieldSupplier.apply(instance).entrySet()) {
            jsonGenerator.writeFieldName(entry.getKey());
            valueWriter.accept(jsonGenerator, entry.getValue());
        }
        jsonGenerator.writeEndObject();
    }
}
