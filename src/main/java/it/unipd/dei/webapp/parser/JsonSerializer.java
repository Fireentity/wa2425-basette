package it.unipd.dei.webapp.parser;

import com.fasterxml.jackson.core.JsonGenerator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class JsonSerializer<T> {
    private final List<FieldSerializer<T>> serializers = new ArrayList<>();

    public void toJson(T instance, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeStartObject();
        for (FieldSerializer<T> serializer : serializers) {
            serializer.serialize(instance, jsonGenerator);
        }
        jsonGenerator.writeEndObject();
    }

    public JsonSerializer<T> addInt(String name, Function<T,Integer> fieldSupplier) {
        serializers.add((instance, jsonGenerator) -> write(name, fieldSupplier.apply(instance), jsonGenerator));
        return this;
    }

    public <E extends Enum<E>> JsonSerializer<T> addEnum(String name, Function<T,Enum<E>> fieldSupplier) {
        serializers.add((instance, jsonGenerator) -> write(name, fieldSupplier.apply(instance), jsonGenerator));
        return this;
    }

    public JsonSerializer<T> addLong(String name, Function<T,Long> fieldSupplier) {
        serializers.add((instance, jsonGenerator) -> write(name, fieldSupplier.apply(instance), jsonGenerator));
        return this;
    }

    public JsonSerializer<T> addString(String name, Function<T,String> fieldSupplier) {
        serializers.add((instance, jsonGenerator) -> write(name, fieldSupplier.apply(instance), jsonGenerator));
        return this;
    }

    public JsonSerializer<T> addBoolean(String name, Function<T,Boolean> fieldSupplier) {
        serializers.add((instance, jsonGenerator) -> write(name, fieldSupplier.apply(instance), jsonGenerator));
        return this;
    }

    public JsonSerializer<T> addShort(String name, Function<T,Short> fieldSupplier) {
        serializers.add((instance, jsonGenerator) -> write(name, fieldSupplier.apply(instance), jsonGenerator));
        return this;
    }

    public <V> JsonSerializer<T> addList(String name, JsonSerializer<V> serializer, Function<T,List<V>> fieldSupplier) {
        serializers.add((instance, jsonGenerator) -> write(name, fieldSupplier.apply(instance), serializer, jsonGenerator));
        return this;
    }

    public <K,V> JsonSerializer<T> addSimpleMap(String name, Function<T, Map<K,V>> fieldSupplier) {
        serializers.add((instance, jsonGenerator) -> write(name, fieldSupplier.apply(instance), jsonGenerator));
        return this;
    }

    public <K,V> JsonSerializer<T> addObjectMap(String name, JsonSerializer<V> serializer, Function<T, Map<K,V>> fieldSupplier) {
        serializers.add((instance, jsonGenerator) -> write(name, fieldSupplier.apply(instance), serializer, jsonGenerator));
        return this;
    }

    public <V> JsonSerializer<T> addObject(String name, JsonSerializer<V> serializer, Function<T, V> fieldSupplier) {
        serializers.add((instance, jsonGenerator) -> write(name, fieldSupplier.apply(instance), serializer, jsonGenerator));
        return this;
    }

    private static void write(String field, Integer value, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeNumberField(field, value);
    }

    private static void write(String field, Enum<?> value, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeStringField(field, value.toString());
    }

    private static void write(String field, Long value, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeNumberField(field, value);
    }

    private static void write(String field, String value, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeStringField(field, value);
    }

    private static void write(String field, Short value, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeNumberField(field, value);
    }

    private static void write(String field, Boolean value, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeBooleanField(field, value);
    }

    private static <V> void write(String field, List<V> value, JsonSerializer<V> serializer, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeFieldName(field);
        jsonGenerator.writeStartArray();
        for (V item : value) {
            serializer.toJson(item, jsonGenerator);
        }
        jsonGenerator.writeEndArray();
    }

    private static <K,V> void write(String field, Map<K,V> value, JsonSerializer<V> serializer, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeFieldName(field);
        jsonGenerator.writeStartObject();
        for (Map.Entry<K,V> item : value.entrySet()) {
            jsonGenerator.writeFieldName(item.getKey().toString());
            serializer.toJson(item.getValue(), jsonGenerator);
        }
        jsonGenerator.writeEndObject();
    }

    private static <K> void write(String field, Map<K,?> value, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeFieldName(field);
        jsonGenerator.writeStartObject();
        for (Map.Entry<K,?> item : value.entrySet()) {
            jsonGenerator.writeObjectField(item.getKey().toString(),item.getValue());
        }
        jsonGenerator.writeEndObject();
    }

    private static <V> void write(String field, V value, JsonSerializer<V> serializer, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeFieldName(field);
        jsonGenerator.writeStartObject();
        serializer.toJson(value, jsonGenerator);
        jsonGenerator.writeEndObject();
    }
}
