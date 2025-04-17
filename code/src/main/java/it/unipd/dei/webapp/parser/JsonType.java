package it.unipd.dei.webapp.parser;

/**
 * Enum representing the supported JSON data types in the application’s custom parsing logic.
 * <p>
 * This is used to identify and handle different kinds of JSON values when deserializing or
 * validating JSON content in the application.
 * </p>
 */
public enum JsonType {

    /**
     * Represents a JSON floating-point number (e.g., 3.14).
     */
    DOUBLE,

    /**
     * Represents a JSON integer (e.g., 42).
     */
    INT,

    /**
     * Represents a JSON long integer (used for large whole numbers).
     */
    LONG,

    /**
     * Represents a JSON string value (e.g., "hello").
     */
    STRING,

    /**
     * Represents a JSON boolean value (true or false).
     */
    BOOLEAN,

    /**
     * Represents a JSON array (e.g., [1, 2, 3]).
     */
    ARRAY,

    /**
     * Represents a JSON object used as a key-value map (e.g., {"key": "value"}).
     */
    MAP,

    /**
     * Represents a structured JSON object with typed fields (e.g., {"id": 1, "name": "Alice"}).
     */
    OBJECT
}
