package it.unipd.dei.webapp.parser;

import com.fasterxml.jackson.core.JsonGenerator;
import it.unipd.dei.webapp.parser.serializer.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * A utility class for serializing Java objects of type {@code T} into JSON using a configurable field-based approach.
 * <p>
 * This class collects a list of {@link FieldSerializer} instances, each responsible for writing a single field
 * to a {@link JsonGenerator}. It supports primitives, lists, maps, enums, and nested objects.
 * </p>
 *
 * @param <T> the type of the object to serialize.
 */
public class JsonSerializer<T> {

    /**
     * List of field-specific serializers used to convert each field of the object into JSON.
     */
    private final List<FieldSerializer<T>> serializers = new ArrayList<>();

    /**
     * Serializes the given instance of {@code T} into a JSON object.
     *
     * @param instance      the object to serialize.
     * @param jsonGenerator the Jackson {@code JsonGenerator} used to write the JSON output.
     * @throws IOException if an I/O error occurs during serialization.
     */
    public void toJson(T instance, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeStartObject();
        for (FieldSerializer<T> serializer : serializers) {
            serializer.serialize(instance, jsonGenerator);
        }
        jsonGenerator.writeEndObject();
    }

    /**
     * Registers an int field for serialization.
     *
     * @param fieldName     the name of the field in the JSON.
     * @param fieldSupplier a function that extracts the integer value from the object.
     * @return the current {@code JsonSerializer} instance (for chaining).
     */
    public JsonSerializer<T> addInt(String fieldName, Function<T, Integer> fieldSupplier) {
        serializers.add(PrimitiveSerializer.intSerializer(fieldName, fieldSupplier));
        return this;
    }

    /**
     * Registers a long field for serialization.
     *
     * @param fieldName     the name of the field in the JSON.
     * @param fieldSupplier a function that extracts the long value from the object.
     * @return the current {@code JsonSerializer} instance (for chaining).
     */
    public JsonSerializer<T> addLong(String fieldName, Function<T, Long> fieldSupplier) {
        serializers.add(PrimitiveSerializer.longSerializer(fieldName, fieldSupplier));
        return this;
    }

    /**
     * Registers a string field for serialization.
     *
     * @param fieldName     the name of the field in the JSON.
     * @param fieldSupplier a function that extracts the string value from the object.
     * @return the current {@code JsonSerializer} instance (for chaining).
     */
    public JsonSerializer<T> addString(String fieldName, Function<T, String> fieldSupplier) {
        serializers.add(PrimitiveSerializer.stringSerializer(fieldName, fieldSupplier));
        return this;
    }

    /**
     * Registers a boolean field for serialization.
     *
     * @param fieldName     the name of the field in the JSON.
     * @param fieldSupplier a function that extracts the boolean value from the object.
     * @return the current {@code JsonSerializer} instance (for chaining).
     */
    public JsonSerializer<T> addBoolean(String fieldName, Function<T, Boolean> fieldSupplier) {
        serializers.add(PrimitiveSerializer.booleanSerializer(fieldName, fieldSupplier));
        return this;
    }

    /**
     * Registers an enum field for serialization.
     *
     * @param fieldName     the name of the field in the JSON.
     * @param fieldSupplier a function that extracts the enum value from the object.
     * @param <E>           the enum type.
     * @return the current {@code JsonSerializer} instance (for chaining).
     */
    public <E extends Enum<E>> JsonSerializer<T> addEnum(String fieldName, Function<T, E> fieldSupplier) {
        serializers.add(new EnumSerializer<>(fieldName, fieldSupplier));
        return this;
    }

    /**
     * Registers a field of a list of strings to be serialized as a JSON array.
     *
     * @param fieldName     the name of the field in the resulting JSON object.
     * @param fieldSupplier a function that extracts the list of strings from an instance of {@code T}.
     * @return the current {@code JsonSerializer} instance for method chaining.
     */
    public JsonSerializer<T> addStringList(String fieldName, Function<T, List<String>> fieldSupplier) {
        serializers.add(PrimitiveListSerializer.stringSerializer(fieldName, fieldSupplier));
        return this;
    }

    /**
     * Registers a field of a list of integers to be serialized as a JSON array.
     *
     * @param fieldName     the name of the field in the resulting JSON object.
     * @param fieldSupplier a function that extracts the list of integers from an instance of {@code T}.
     * @return the current {@code JsonSerializer} instance for method chaining.
     */
    public JsonSerializer<T> addIntList(String fieldName, Function<T, List<Integer>> fieldSupplier) {
        serializers.add(PrimitiveListSerializer.intSerializer(fieldName, fieldSupplier));
        return this;
    }

    /**
     * Registers a field of a list of booleans to be serialized as a JSON array.
     *
     * @param fieldName     the name of the field in the resulting JSON object.
     * @param fieldSupplier a function that extracts the list of booleans from an instance of {@code T}.
     * @return the current {@code JsonSerializer} instance for method chaining.
     */
    public JsonSerializer<T> addBooleanList(String fieldName, Function<T, List<Boolean>> fieldSupplier) {
        serializers.add(PrimitiveListSerializer.booleanSerializer(fieldName, fieldSupplier));
        return this;
    }


    /**
     * Registers a field of a list of custom objects to be serialized as a JSON array using a nested {@code JsonSerializer}.
     *
     * @param fieldName     the name of the field in the resulting JSON object.
     * @param serializer    the serializer used to convert each object in the list.
     * @param fieldSupplier a function that extracts the list of objects from an instance of {@code T}.
     * @param <V>           the type of objects in the list.
     * @return the current {@code JsonSerializer} instance for method chaining.
     */
    public <V> JsonSerializer<T> addObjectList(String fieldName, JsonSerializer<V> serializer, Function<T, List<V>> fieldSupplier) {
        serializers.add(new ObjectListSerializer<>(fieldName, fieldSupplier, serializer));
        return this;
    }

    /**
     * Registers a field of a map of string values to be serialized as a JSON object.
     *
     * @param fieldName     the name of the field in the resulting JSON object.
     * @param fieldSupplier a function that extracts the map from an instance of {@code T}.
     * @return the current {@code JsonSerializer} instance for method chaining.
     */
    public JsonSerializer<T> addStringMap(String fieldName, Function<T, Map<String, String>> fieldSupplier) {
        PrimitiveMapSerializer<T, String> serializer = PrimitiveMapSerializer.stringSerializer(fieldName, fieldSupplier);
        serializers.add(serializer);
        return this;
    }

    /**
     * Registers a field of a map of integer values to be serialized as a JSON object.
     *
     * @param fieldName     the name of the field in the resulting JSON object.
     * @param fieldSupplier a function that extracts the map from an instance of {@code T}.
     * @return the current {@code JsonSerializer} instance for method chaining.
     */
    public JsonSerializer<T> addIntMap(String fieldName, Function<T, Map<String, Integer>> fieldSupplier) {
        PrimitiveMapSerializer<T, Integer> serializer = PrimitiveMapSerializer.intSerializer(fieldName, fieldSupplier);
        serializers.add(serializer);
        return this;
    }

    /**
     * Registers a field of a map of boolean values to be serialized as a JSON object.
     *
     * @param fieldName     the name of the field in the resulting JSON object.
     * @param fieldSupplier a function that extracts the map from an instance of {@code T}.
     * @return the current {@code JsonSerializer} instance for method chaining.
     */
    public JsonSerializer<T> addBooleanMap(String fieldName, Function<T, Map<String, Boolean>> fieldSupplier) {
        PrimitiveMapSerializer<T, Boolean> serializer = PrimitiveMapSerializer.booleanSerializer(fieldName, fieldSupplier);
        serializers.add(serializer);
        return this;
    }

    /**
     * Registers a field of a map of custom objects to be serialized using a nested {@code JsonSerializer}.
     *
     * @param fieldName     the name of the field in the resulting JSON object.
     * @param serializer    the serializer used to convert each object in the map.
     * @param fieldSupplier a function that extracts the map from an instance of {@code T}.
     * @param <K>           the key type (usually String for JSON).
     * @param <V>           the value type.
     * @return the current {@code JsonSerializer} instance for method chaining.
     */
    public <K, V> JsonSerializer<T> addObjectMap(String fieldName, JsonSerializer<V> serializer, Function<T, Map<String, V>> fieldSupplier) {
        serializers.add(new ObjectMapSerializer<>(fieldName, serializer, fieldSupplier));
        return this;
    }

    /**
     * Registers a nested object field to be serialized using another {@code JsonSerializer}.
     *
     * @param fieldName     the name of the field in the resulting JSON object.
     * @param serializer    the serializer used to convert the nested object.
     * @param fieldSupplier a function that extracts the nested object from an instance of {@code T}.
     * @param <V>           the type of the nested object.
     * @return the current {@code JsonSerializer} instance for method chaining.
     */
    public <V> JsonSerializer<T> addObject(String fieldName, JsonSerializer<V> serializer, Function<T, V> fieldSupplier) {
        serializers.add(new ObjectSerializer<>(fieldName, serializer, fieldSupplier));
        return this;
    }
}
