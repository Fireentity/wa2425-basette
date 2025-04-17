package it.unipd.dei.webapp.parser.deserializer;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import it.unipd.dei.webapp.parser.FieldDeserializer;
import it.unipd.dei.webapp.parser.JsonType;
import it.unipd.dei.webapp.parser.validator.ContainerValidator;
import it.unipd.dei.webapp.parser.validator.Validator;
import it.unipd.dei.webapp.util.JsonUtil;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class PrimitiveMapDeserializer implements FieldDeserializer {
    private final ContainerValidator mapValidator;
    private final Validator mapElementValidator;
    private final JsonType type;
    private final String fieldName;

    public static PrimitiveMapDeserializer numberMapDeserializer(String fieldName, Validator validator, boolean nullable) {
        return new PrimitiveMapDeserializer(fieldName, validator, JsonType.INT, nullable);
    }

    public static PrimitiveMapDeserializer booleanMapDeserializer(String fieldName, Validator validator, boolean nullable) {
        return new PrimitiveMapDeserializer(fieldName, validator, JsonType.BOOLEAN, nullable);
    }

    public static PrimitiveMapDeserializer createFloatingNumber(String fieldName, Validator validator, boolean nullable) {
        return new PrimitiveMapDeserializer(fieldName, validator, JsonType.DOUBLE, nullable);
    }

    public static PrimitiveMapDeserializer stringMapDeserializer(String fieldName, Validator validator, boolean nullable) {
        return new PrimitiveMapDeserializer(fieldName, validator, JsonType.STRING, nullable);
    }

    // Not allowing keys to be null for this implementation
    private PrimitiveMapDeserializer(String fieldName, Validator mapElementValidator, JsonType type, boolean nullable) {
        this.mapElementValidator = mapElementValidator;
        this.type = type;
        this.mapValidator = ContainerValidator.mapValidator(nullable);
        this.fieldName = fieldName;
    }

    @Override
    public Object fromJson(JsonParser jsonParser) throws IOException {
        JsonToken currentJsonToken = jsonParser.getCurrentToken();
        String error = mapValidator.validate(currentJsonToken, jsonParser);
        if (error != null) {
            throw new JsonParseException(jsonParser, "Invalid token found for field '" + fieldName + "'. " + error);
        }

        Map<String, Object> map = new HashMap<>();
        while (jsonParser.nextToken() != JsonToken.END_OBJECT) {
            String keyName = jsonParser.getCurrentName();
            JsonToken currentToken = jsonParser.nextToken();
            String nestedError = mapElementValidator.validate(currentToken, jsonParser);
            if (nestedError != null) {
                throw new JsonParseException(
                        jsonParser,
                        "Invalid token found for element of with key %s in map field '%s'. %s".formatted(
                                keyName,
                                fieldName,
                                nestedError
                        )
                );
            }

            map.put(keyName, JsonUtil.parse(type, jsonParser));
        }
        return map;
    }

    @Override
    public Validator getValidator() {
        return mapValidator;
    }
}
