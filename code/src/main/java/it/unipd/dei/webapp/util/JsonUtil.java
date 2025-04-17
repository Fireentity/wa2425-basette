package it.unipd.dei.webapp.util;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import it.unipd.dei.webapp.parser.JsonType;

import java.io.IOException;
import java.util.Map;

public class JsonUtil {
    private static final Map<JsonType, CheckedFunction<JsonParser,?, IOException>> PRIMITIVE_TYPE_CONVERTION_MAP = Map.of(
            JsonType.INT, JsonUtil::parseInt,
            JsonType.LONG, JsonUtil::parseLong,
            JsonType.DOUBLE, JsonUtil::parseFloat,
            JsonType.BOOLEAN, JsonUtil::parseBoolean,
            JsonType.STRING, JsonUtil::parseString
    );

    private static Object parseInt(JsonParser jsonParser) throws IOException {
        if(jsonParser.getCurrentToken() == JsonToken.VALUE_NULL) {
            return null;
        }
        return jsonParser.getValueAsInt();
    }

    private static Object parseLong(JsonParser jsonParser) throws IOException {
        if(jsonParser.getCurrentToken() == JsonToken.VALUE_NULL) {
            return null;
        }
        return jsonParser.getValueAsLong();
    }


    private static Object parseFloat(JsonParser jsonParser) throws IOException {
        if(jsonParser.getCurrentToken() == JsonToken.VALUE_NULL) {
            return null;
        }
        return jsonParser.getValueAsDouble();
    }

    private static Object parseBoolean(JsonParser jsonParser) throws IOException {
        if(jsonParser.getCurrentToken() == JsonToken.VALUE_NULL) {
            return null;
        }
        return jsonParser.getValueAsBoolean();
    }

    private static Object parseString(JsonParser jsonParser) throws IOException {
        return jsonParser.getValueAsString();
    }

    public static <T> T parse(JsonType type, JsonParser jsonParser) throws IOException {
        return (T) PRIMITIVE_TYPE_CONVERTION_MAP.get(type).apply(jsonParser);
    }
}
