package it.unipd.dei.webapp.parser;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;


public class JsonDeserializer<T> {
    private final Map<String, FieldDeserializer> deserializers = new HashMap<>();
    private final Function<ParsedJson, T> parsedJsonConsumer;

    public JsonDeserializer(Function<ParsedJson, T> parsedJsonConsumer) {
        this.parsedJsonConsumer = parsedJsonConsumer;
    }

    public JsonDeserializer<T> addInt(String fieldName) {
        deserializers.put(fieldName, JsonParser::getValueAsInt);
        return this;
    }

    public <E extends Enum<E>> JsonDeserializer<T> addEnum(String fieldName, Class<E> clazz) {
        deserializers.put(fieldName, (parser) -> Enum.valueOf(clazz, parser.getValueAsString()));
        return this;
    }

    public JsonDeserializer<T> addLong(String fieldName) {
        deserializers.put(fieldName, JsonParser::getValueAsLong);
        return this;
    }

    public JsonDeserializer<T> addShort(String fieldName) {
        deserializers.put(fieldName, JsonParser::getValueAsInt);
        return this;
    }

    public JsonDeserializer<T> addBoolean(String fieldName) {
        deserializers.put(fieldName, JsonParser::getValueAsBoolean);
        return this;
    }

    public JsonDeserializer<T> addString(String fieldName) {
        deserializers.put(fieldName, JsonParser::getValueAsString);
        return this;
    }

    public <V> JsonDeserializer<T> addList(String fieldName, JsonDeserializer<V> deserializer) {
        deserializers.put(fieldName, (parser) -> parseList(parser, deserializer));
        return this;
    }

    public JsonDeserializer<T> addStringMap(String fieldName) {
        deserializers.put(fieldName, (parser) -> parseSimpleMap(parser, JsonParser::getValueAsString));
        return this;
    }

    public JsonDeserializer<T> addIntMap(String fieldName) {
        deserializers.put(fieldName, (parser) -> parseSimpleMap(parser, JsonParser::getValueAsInt));
        return this;
    }

    public JsonDeserializer<T> addBooleanMap(String fieldName) {
        deserializers.put(fieldName, (parser) -> parseSimpleMap(parser, JsonParser::getValueAsBoolean));
        return this;
    }

    public <V> JsonDeserializer<T> addObjectMap(String fieldName, JsonDeserializer<V> deserializer) {
        deserializers.put(fieldName, (parser) -> parseObjectMap(parser, deserializer));
        return this;
    }

    public <V> JsonDeserializer<T> addObject(String fieldName, JsonDeserializer<V> deserializer) {
        deserializers.put(fieldName, deserializer::fromJson);
        return this;
    }

    public T fromJson(JsonParser parser) throws IOException {
        Map<String, Object> fieldValues = new HashMap<>();
        do {
            if (parser.getCurrentToken() == JsonToken.FIELD_NAME) {
                String fieldName = parser.getCurrentName();
                parser.nextToken();
                Object value = deserializers.get(fieldName).fromJson(parser);
                fieldValues.put(fieldName, value);
            }
            parser.nextToken();
        } while (parser.currentToken() != JsonToken.END_OBJECT);

        return parsedJsonConsumer.apply(new ParsedJson(fieldValues));
    }

    private <V> Object parseList(JsonParser parser, JsonDeserializer<V> deserializer) throws IOException {
        if (parser.currentToken() != JsonToken.START_ARRAY) {
            throw new IllegalStateException("Unable to parse json map");
        }
        List<Object> list = new ArrayList<>();
        while (parser.nextToken() != JsonToken.END_ARRAY) {
            list.add(deserializer.fromJson(parser));
        }
        return list;
    }

    private Object parseSimpleMap(JsonParser parser, FieldDeserializer deserializer) throws IOException {
        if (parser.currentToken() != JsonToken.START_OBJECT) {
            throw new IllegalStateException("Unable to parse json map");
        }
        parser.nextToken();
        Map<String, Object> map = new HashMap<>();
        while (parser.nextToken() != JsonToken.END_OBJECT) {
            String fieldName = parser.getCurrentName();
            parser.nextToken();
            map.put(fieldName, deserializer.fromJson(parser));
        }
        return map;
    }

    private <V> Object parseObjectMap(JsonParser parser, JsonDeserializer<V> deserializer) throws IOException {
        if (parser.currentToken() != JsonToken.START_OBJECT) {
            throw new IllegalStateException("Unable to parse json map");
        }
        parser.nextToken();
        Map<String, Object> map = new HashMap<>();
        while (parser.currentToken() != JsonToken.END_OBJECT) {
            String fieldName = parser.getCurrentName();
            parser.nextToken();
            map.put(fieldName, deserializer.fromJson(parser));
        }
        return map;
    }
}
