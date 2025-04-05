package it.unipd.dei.webapp.parser;

import com.fasterxml.jackson.core.JsonParser;

import java.io.IOException;

@FunctionalInterface
public interface FieldDeserializer {
    Object fromJson(JsonParser jsonParser) throws IOException;
}
