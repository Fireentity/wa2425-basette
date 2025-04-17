package it.unipd.dei.webapp.parser;

import java.util.Map;

/**
 * Represents a parsed JSON object where fields are stored as key-value pairs.
 * <p>
 * This class provides a type-safe interface to access deserialized JSON properties
 * by their field names. It is used as an intermediate structure in custom
 * deserialization logic.
 * </p>
 */
public class ParsedJson {

    /**
     * A map storing field names and their associated deserialized values.
     */
    private final Map<String, Object> fieldValues;

    /**
     * Constructs a new {@code ParsedJson} instance with the given field map.
     *
     * @param fieldValues a map of field names to their corresponding deserialized values.
     */
    public ParsedJson(Map<String, Object> fieldValues) {
        this.fieldValues = fieldValues;
    }


    /**
     * Retrieves the value associated with a given field name and casts it to the expected type.
     *
     * @param fieldName the name of the field to retrieve.
     * @param <T>       the expected return type.
     * @return the value associated with the field, or {@code null} if the field is not present.
     */
    public <T> T get(String fieldName) {
        return (T) fieldValues.get(fieldName);
    }
}
