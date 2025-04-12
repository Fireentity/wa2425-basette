package it.unipd.dei.webapp.parser;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;


/**
 * A utility class that simplifies the serialization and deserialization of resource objects to and from JSON.
 * <p>
 * This class wraps a {@link JsonSerializer} and {@link JsonDeserializer} for a specific type {@code T}
 * and provides a fluent API for defining how fields in the object are mapped to JSON keys.
 * </p>
 *
 * @param <T> the type of the object to be serialized/deserialized.
 */
public class ResourceJsonParser<T> {

    /**
     * The serializer used to convert {@code T} instances to JSON.
     */
    private final JsonSerializer<T> serializer;

    /**
     * The deserializer used to convert JSON input into {@code T} instances.
     */
    private final JsonDeserializer<T> deserializer;

    /**
     * Constructs a new {@code ResourceJsonParser} with the specified deserialization logic.
     *
     * @param parsedJsonConsumer a function that takes a {@link ParsedJson} and returns an instance of {@code T}.
     */
    public ResourceJsonParser(Function<ParsedJson, T> parsedJsonConsumer) {
        this.deserializer = new JsonDeserializer<>(parsedJsonConsumer);
        this.serializer = new JsonSerializer<>();
    }



    // --- FIELD DEFINITION HELPERS (FOR SERIALIZATION + DESERIALIZATION) ---

    /**
     * Adds an enum field that must not be null.
     */
    public <E extends Enum<E>> ResourceJsonParser<T> addEnumNotNull(
            String name,
            Class<E> clazz,
            Function<T, E> fieldSupplier) {
        serializer.addEnum(name, fieldSupplier);
        deserializer.addEnum(name, clazz, false);
        return this;
    }

    public ResourceJsonParser<T> addIntNotNull(String name, Function<T, Integer> fieldSupplier) {
        serializer.addInt(name, fieldSupplier);
        deserializer.addInt(name, false);
        return this;
    }

    // Delegate method for Int fields (NotNull)
    public ResourceJsonParser<T> addLongNotNull(String name, Function<T, Long> fieldSupplier) {
        serializer.addLong(name, fieldSupplier);
        deserializer.addLong(name, false);
        return this;
    }

    // Delegate method for Boolean fields (NotNull)
    public ResourceJsonParser<T> addBooleanNotNull(String name, Function<T, Boolean> fieldSupplier) {
        serializer.addBoolean(name, fieldSupplier);
        deserializer.addBoolean(name, false);
        return this;
    }

    // Delegate method for String fields (NotNull)
    public ResourceJsonParser<T> addStringNotNull(String name, Function<T, String> fieldSupplier) {
        serializer.addString(name, fieldSupplier);
        deserializer.addString(name, false);
        return this;
    }

    // Delegate method for Regex String fields (NotNull)
    public ResourceJsonParser<T> addRegexStringNotNull(String name, String regex, Function<T, String> fieldSupplier) {
        serializer.addString(name, fieldSupplier);
        deserializer.addRegexString(name, regex, false);
        return this;
    }

    // Delegate method for String List fields (NotNull)
    public ResourceJsonParser<T> addStringListNotNull(String name, Function<T, List<String>> fieldSupplier) {
        serializer.addStringList(name, fieldSupplier);
        deserializer.addStringList(name, false, false);
        return this;
    }

    // Delegate method for Number List fields (NotNull)
    public ResourceJsonParser<T> addIntListNotNull(String name, Function<T, List<Integer>> fieldSupplier) {
        serializer.addIntList(name, fieldSupplier);
        deserializer.addIntList(name, false, false);
        return this;
    }

    // Delegate method for Boolean List fields (NotNull)
    public ResourceJsonParser<T> addBooleanListNotNull(String name, Function<T, List<Boolean>> fieldSupplier) {
        serializer.addBooleanList(name, fieldSupplier);
        deserializer.addBooleanList(name, false, false);
        return this;
    }

    public <V> ResourceJsonParser<T> addObjectListNotNull(String name, ResourceJsonParser<V> parser, Function<T, List<V>> fieldSupplier) {
        serializer.addObjectList(name, parser.serializer, fieldSupplier);
        deserializer.addObjectList(name, parser.deserializer, false);
        return this;
    }

    // Delegate method for String Map fields (NotNull)
    public ResourceJsonParser<T> addStringMapNotNull(String name, Function<T, Map<String, String>> fieldSupplier) {
        serializer.addStringMap(name, fieldSupplier);
        deserializer.addStringMap(name, false, false);
        return this;
    }

    // Delegate method for Number Map fields (NotNull)
    public ResourceJsonParser<T> addIntMapNotNull(String name, Function<T, Map<String, Integer>> fieldSupplier) {
        serializer.addIntMap(name, fieldSupplier);
        deserializer.addIntMap(name, false, false);
        return this;
    }

    // Delegate method for Boolean Map fields (NotNull)
    public ResourceJsonParser<T> addBooleanMapNotNull(String name, Function<T, Map<String, Boolean>> fieldSupplier) {
        serializer.addBooleanMap(name, fieldSupplier);
        deserializer.addBooleanMap(name, false, false);
        return this;
    }

    // Delegate method for Object Map fields (NotNull)
    public <V> ResourceJsonParser<T> addObjectMapNotNull(String name,
                                                         ResourceJsonParser<V> parser,
                                                         Function<T, Map<String, V>> fieldSupplier) {
        serializer.addObjectMap(name, parser.serializer, fieldSupplier);
        deserializer.addObjectMapNotNull(name, parser.deserializer);
        return this;
    }

    // Delegate method for nested Object fields (NotNull)
    public <V> ResourceJsonParser<T> addObjectNotNull(String name,
                                                      ResourceJsonParser<V> objectDeserializer,
                                                      Function<T, V> fieldSupplier) {
        serializer.addObject(name, objectDeserializer.serializer, fieldSupplier);
        deserializer.addObject(name, objectDeserializer.deserializer, false);
        return this;
    }


    /**
     * Deserializes an instance of {@code T} from a JSON input stream.
     * Throws an exception if any validation or parsing error occurs.
     *
     * @param parser the JSON parser instance.
     * @return the deserialized object of type {@code T}.
     * @throws IOException if an I/O error occurs.
     */
    public T fromJson(JsonParser parser) throws IOException {
        parser.nextToken();
        return deserializer.fromJson(parser);
    }

    /**
     * Serializes an instance of {@code T} into JSON using the configured serializer.
     *
     * @param instance      the object to serialize.
     * @param jsonGenerator the Jackson JSON generator used for writing the output.
     * @throws IOException if an I/O error occurs during writing.
     */
    public void toJson(T instance, JsonGenerator jsonGenerator) throws IOException {
        serializer.toJson(instance, jsonGenerator);
    }
}
