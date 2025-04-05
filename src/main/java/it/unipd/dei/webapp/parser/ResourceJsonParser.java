package it.unipd.dei.webapp.parser;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ResourceJsonParser<T> {
    private final JsonSerializer<T> serializer;
    private final JsonDeserializer<T> deserializer;

    public ResourceJsonParser(Function<ParsedJson, T> parsedJsonConsumer) {
        this.deserializer = new JsonDeserializer<>(parsedJsonConsumer);
        this.serializer = new JsonSerializer<>();
    }

    public <E extends Enum<E>> ResourceJsonParser<T> addEnum(String name,Class<E> clazz, Function<T,Enum<E>> fieldSupplier) {
        serializer.addEnum(name, fieldSupplier);
        deserializer.addEnum(name, clazz);
        return this;
    }

    public ResourceJsonParser<T> addInt(String name, Function<T,Integer> fieldSupplier) {
        serializer.addInt(name, fieldSupplier);
        deserializer.addInt(name);
        return this;
    }

    public ResourceJsonParser<T> addLong(String name, Function<T,Long> fieldSupplier) {
        serializer.addLong(name, fieldSupplier);
        deserializer.addLong(name);
        return this;
    }

    public ResourceJsonParser<T> addBoolean(String name, Function<T,Boolean> fieldSupplier) {
        serializer.addBoolean(name, fieldSupplier);
        deserializer.addBoolean(name);
        return this;
    }

    public ResourceJsonParser<T> addShort(String name, Function<T,Short> fieldSupplier) {
        serializer.addShort(name, fieldSupplier);
        deserializer.addShort(name);
        return this;
    }

    public ResourceJsonParser<T> addString(String name, Function<T,String> fieldSupplier) {
        serializer.addString(name, fieldSupplier);
        deserializer.addString(name);
        return this;
    }

    public <V> ResourceJsonParser<T> addList(String name, ResourceJsonParser<V> parser, Function<T, List<V>> fieldSupplier) {
        serializer.addList(name, parser.serializer, fieldSupplier);
        deserializer.addList(name, parser.deserializer);
        return this;
    }

    public <K> ResourceJsonParser<T> addIntMap(String name, Function<T, Map<K,Integer>> fieldSupplier) {
        serializer.addSimpleMap(name, fieldSupplier);
        deserializer.addIntMap(name);
        return this;
    }

    public <K> ResourceJsonParser<T> addStringMap(String name, Function<T, Map<K,String>> fieldSupplier) {
        serializer.addSimpleMap(name, fieldSupplier);
        deserializer.addStringMap(name);
        return this;
    }

    public <K> ResourceJsonParser<T> addBooleanMap(String name, Function<T, Map<K,Boolean>> fieldSupplier) {
        serializer.addSimpleMap(name, fieldSupplier);
        deserializer.addBooleanMap(name);
        return this;
    }

    public <K,V> ResourceJsonParser<T> addObjectMap(String name, ResourceJsonParser<V> parser, Function<T, Map<K,V>> fieldSupplier) {
        serializer.addObjectMap(name, parser.serializer, fieldSupplier);
        deserializer.addObjectMap(name, parser.deserializer);
        return this;
    }

    public <V> ResourceJsonParser<T> addObject(String name, ResourceJsonParser<V> parser, Function<T, V> fieldSupplier) {
        serializer.addObject(name, parser.serializer, fieldSupplier);
        deserializer.addObject(name, parser.deserializer);
        return this;
    }

    public T fromJson(JsonParser parser) throws IOException {
        parser.nextToken();
        return deserializer.fromJson(parser);
    }

    public void toJson(T instance, JsonGenerator jsonGenerator) throws IOException {
        serializer.toJson(instance, jsonGenerator);
    }
}
