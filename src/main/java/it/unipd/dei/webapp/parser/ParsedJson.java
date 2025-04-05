package it.unipd.dei.webapp.parser;

import java.util.Map;

public class ParsedJson {
    private final Map<String, Object> fieldValues;

    public ParsedJson(Map<String, Object> fieldValues) {
        this.fieldValues = fieldValues;
    }

    public <T> T get(String fieldName) {
        return (T) fieldValues.get(fieldName);
    }
}
