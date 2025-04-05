package it.unipd.dei.webapp.rest.resources;

import org.apache.logging.log4j.Logger;

import java.util.Map;

public class ParsedRoutePattern {
    private final Map<String, String> properties;

    /**
     * Constructs a ParsedUrl instance.
     *
     * @param properties a map of properties extracted from the URL.
     */
    public ParsedRoutePattern(Map<String, String> properties) {
        this.properties = properties;
    }

    /**
     * Returns the string value of a property.
     *
     * @param propertyName the property name.
     * @return the property value, or null if not found.
     */
    public String getProperty(String propertyName) {
        return properties.get(propertyName);
    }

    public int getInt(String propertyName, Logger logger) {
        String value = properties.get(propertyName);
        if (value == null) {
            logger.error("Missing property: {}", propertyName);
            throw new IllegalArgumentException("Missing property: " + propertyName);
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            logger.error("Invalid int value for property {}: {}", propertyName, value, e);
            throw new IllegalArgumentException("Invalid int value for property " + propertyName + ": " + value, e);
        }
    }

    public String getString(String propertyName, Logger logger) {
        String value = properties.get(propertyName);
        if (value == null) {
            logger.error("Missing property: {}", propertyName);
            throw new IllegalArgumentException("Missing property: " + propertyName);
        }
        return value;
    }

    public long getLong(String propertyName, Logger logger) {
        String value = properties.get(propertyName);
        if (value == null) {
            logger.error("Missing property: {}", propertyName);
            throw new IllegalArgumentException("Missing property: " + propertyName);
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            logger.error("Invalid long value for property {}: {}", propertyName, value, e);
            throw new IllegalArgumentException("Invalid long value for property " + propertyName + ": " + value, e);
        }
    }

    public double getDouble(String propertyName, Logger logger) {
        String value = properties.get(propertyName);
        if (value == null) {
            logger.error("Missing property: {}", propertyName);
            throw new IllegalArgumentException("Missing property: " + propertyName);
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            logger.error("Invalid double value for property {}: {}", propertyName, value, e);
            throw new IllegalArgumentException("Invalid double value for property " + propertyName + ": " + value, e);
        }
    }

    public boolean getBoolean(String propertyName, Logger logger) {
        String value = properties.get(propertyName);
        if (value == null) {
            logger.error("Missing property: {}", propertyName);
            throw new IllegalArgumentException("Missing property: " + propertyName);
        }
        if (!"true".equalsIgnoreCase(value) && !"false".equalsIgnoreCase(value)) {
            logger.error("Invalid boolean value for property {}: {}", propertyName, value);
            throw new IllegalArgumentException("Invalid boolean value for property " + propertyName + ": " + value);
        }
        return Boolean.parseBoolean(value);
    }
}
