package it.unipd.dei.webapp.parser;

import com.fasterxml.jackson.core.JsonGenerator;

import java.io.IOException;

@FunctionalInterface
public interface FieldSerializer<T> {
    void serialize(T instance, JsonGenerator jsonGenerator) throws IOException;
}
