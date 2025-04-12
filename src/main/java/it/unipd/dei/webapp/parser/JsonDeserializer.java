package it.unipd.dei.webapp.parser;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import it.unipd.dei.webapp.parser.deserializer.*;
import it.unipd.dei.webapp.parser.validator.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;


public class JsonDeserializer<T> {
    private final Map<String, FieldDeserializer> deserializers = new HashMap<>();
    private final Function<ParsedJson, T> parsedJsonConsumer;

    public JsonDeserializer(Function<ParsedJson, T> parsedJsonConsumer) {
        this.parsedJsonConsumer = parsedJsonConsumer;
    }

    public JsonDeserializer<T> addNumberNotNull(String fieldName) {
        return addInt(fieldName, false);
    }

    public JsonDeserializer<T> addDoubleNotNull(String fieldName) {
        return addDouble(fieldName, false);
    }

    public JsonDeserializer<T> addBooleanNotNull(String fieldName) {
        return addBoolean(fieldName, false);
    }

    public JsonDeserializer<T> addStringNotNull(String fieldName) {
        return addString(fieldName, false);
    }

    public JsonDeserializer<T> addRegexStringNotNull(String fieldName, String regex) {
        return addRegexString(fieldName, regex, false);
    }

    public <E extends Enum<E>> JsonDeserializer<T> addEnumNotNull(String fieldName, Class<E> clazz) {
        return addEnum(fieldName, clazz, false);
    }

    public JsonDeserializer<T> addStringListNotNull(String fieldName) {
        return addStringList(fieldName, false, false);
    }

    public JsonDeserializer<T> addIntListNotNull(String fieldName) {
        return addIntList(fieldName, false, false);
    }

    public JsonDeserializer<T> addBooleanListNotNull(String fieldName) {
        return addBooleanList(fieldName, false, false);
    }

    public JsonDeserializer<T> addStringMapNotNull(String fieldName) {
        return addStringMap(fieldName, false, false);
    }

    public JsonDeserializer<T> addNumberMapNotNull(String fieldName) {
        return addIntMap(fieldName, false, false);
    }

    public JsonDeserializer<T> addBooleanMapNotNull(String fieldName) {
        return addBooleanMap(fieldName, false, false);
    }

    public <V> JsonDeserializer<T> addObjectMapNotNull(String fieldName, JsonDeserializer<V> deserializer) {
        return addObjectMap(fieldName, deserializer, false);
    }

    public <V> JsonDeserializer<T> addObjectNotNull(String fieldName, JsonDeserializer<V> deserializer) {
        return addObject(fieldName, deserializer, false);
    }

    public JsonDeserializer<T> addInt(String fieldName, boolean nullable) {
        Validator validator = PrimitiveValidator.numberValidator(nullable);
        FieldDeserializer deserializer = PrimitiveDeserializer.intDeserializer(fieldName, validator);
        deserializers.put(fieldName, deserializer);
        return this;
    }

    public JsonDeserializer<T> addLong(String fieldName, boolean nullable) {
        Validator validator = PrimitiveValidator.numberValidator(nullable);
        FieldDeserializer deserializer = PrimitiveDeserializer.longDeserializer(fieldName, validator);
        deserializers.put(fieldName, deserializer);
        return this;
    }

    public JsonDeserializer<T> addDouble(String fieldName, boolean nullable) {
        Validator validator = PrimitiveValidator.floatingNumberValidator(nullable);
        FieldDeserializer deserializer = PrimitiveDeserializer.doubleDeserializer(fieldName, validator);
        deserializers.put(fieldName, deserializer);
        return this;
    }

    public JsonDeserializer<T> addBoolean(String fieldName, boolean nullable) {
        Validator validator = new BooleanValidator(nullable);
        FieldDeserializer deserializer = PrimitiveDeserializer.booleanDeserializer(fieldName, validator);
        deserializers.put(fieldName, deserializer);
        return this;
    }

    public JsonDeserializer<T> addString(String fieldName, boolean nullable) {
        Validator validator = PrimitiveValidator.stringValidator(nullable);
        FieldDeserializer deserializer = PrimitiveDeserializer.stringDeserializer(fieldName, validator);
        deserializers.put(fieldName, deserializer);
        return this;
    }

    public JsonDeserializer<T> addRegexString(String fieldName, String regex, boolean nullable) {
        Validator validator = new StringRegexValidator(regex, nullable);
        FieldDeserializer deserializer = PrimitiveDeserializer.stringDeserializer(fieldName, validator);
        deserializers.put(fieldName, deserializer);
        return this;
    }

    public <E extends Enum<E>> JsonDeserializer<T> addEnum(String fieldName, Class<E> clazz, boolean nullable) {
        Validator validator = new EnumValidator<>(clazz, nullable);
        FieldDeserializer deserializer = new EnumDeserializer<>(fieldName, clazz, validator);
        deserializers.put(fieldName, deserializer);
        return this;
    }

    public JsonDeserializer<T> addStringList(String fieldName, boolean nullable, boolean nullableElements) {
        Validator validator = PrimitiveValidator.stringValidator(nullableElements);
        FieldDeserializer deserializer = PrimitiveListDeserializer.stringListDeserializer(fieldName, validator, nullable);
        deserializers.put(fieldName, deserializer);
        return this;
    }

    public JsonDeserializer<T> addIntList(String fieldName, boolean nullable, boolean nullableElements) {
        Validator validator = PrimitiveValidator.numberValidator(nullableElements);
        FieldDeserializer deserializer = PrimitiveListDeserializer.intListDeserializer(fieldName, validator, nullable);
        deserializers.put(fieldName, deserializer);
        return this;
    }

    public JsonDeserializer<T> addBooleanList(String fieldName, boolean nullable, boolean nullableElements) {
        Validator validator = new BooleanValidator(nullableElements);
        FieldDeserializer deserializer = PrimitiveListDeserializer.booleanListDeserializer(fieldName, validator, nullable);
        deserializers.put(fieldName, deserializer);
        return this;
    }

    public <V> JsonDeserializer<T> addObjectList(String fieldName, JsonDeserializer<V> deserializer, boolean nullable) {
        ObjectListDeserializer fieldDeserializer = new ObjectListDeserializer(deserializer, fieldName, nullable);
        deserializers.put(fieldName, fieldDeserializer);
        return this;
    }

    public JsonDeserializer<T> addDoubleList(String fieldName, boolean nullable, boolean nullableElements) {
        Validator validator = PrimitiveValidator.numberValidator(nullableElements);
        FieldDeserializer deserializer = PrimitiveListDeserializer.doubleListDeserializer(fieldName, validator, nullable);
        deserializers.put(fieldName, deserializer);
        return this;
    }

    public JsonDeserializer<T> addStringMap(String fieldName, boolean nullable, boolean nullableElements) {
        Validator validator = PrimitiveValidator.stringValidator(nullableElements);
        FieldDeserializer deserializer = PrimitiveMapDeserializer.stringMapDeserializer(fieldName, validator, nullable);
        deserializers.put(fieldName, deserializer);
        return this;
    }

    public JsonDeserializer<T> addIntMap(String fieldName, boolean nullable, boolean nullableElements) {
        Validator validator = PrimitiveValidator.numberValidator(nullableElements);
        FieldDeserializer deserializer = PrimitiveMapDeserializer.numberMapDeserializer(fieldName, validator, nullable);
        deserializers.put(fieldName, deserializer);
        return this;
    }

    public JsonDeserializer<T> addBooleanMap(String fieldName, boolean nullable, boolean nullableElements) {
        Validator validator = new BooleanValidator(nullableElements);
        FieldDeserializer deserializer = PrimitiveMapDeserializer.booleanMapDeserializer(fieldName, validator, nullable);
        deserializers.put(fieldName, deserializer);
        return this;
    }

    public <V> JsonDeserializer<T> addObjectMap(String fieldName, JsonDeserializer<V> deserializer, boolean nullable) {
        FieldDeserializer fieldDeserializer = new ObjectMapDeserializer(deserializer, fieldName, nullable);
        deserializers.put(fieldName, fieldDeserializer);
        return this;
    }

    public <V> JsonDeserializer<T> addObject(String fieldName, JsonDeserializer<V> deserializer, boolean nullable) {
        ObjectDeserializer<V> deserializerWrapper = new ObjectDeserializer<>(fieldName, deserializer, nullable);
        deserializers.put(fieldName, deserializerWrapper);
        return this;
    }

    public T fromJson(JsonParser parser) throws IOException {
        Map<String, Object> fieldValues = new HashMap<>();
        do {
            if (parser.getCurrentToken() == JsonToken.FIELD_NAME) {
                String fieldName = parser.getCurrentName();
                parser.nextToken();

                FieldDeserializer deserializer = deserializers.get(fieldName);
                if (deserializer == null) {
                    // Ignore the field and go on with the parsing
                    continue;
                }

                Object value = deserializer.fromJson(parser);
                fieldValues.put(fieldName, value);
            }
            parser.nextToken();
            if(parser.getCurrentToken() == null) {
                throw new JsonParseException(parser, "Empty json found");
            }
        } while (parser.currentToken() != JsonToken.END_OBJECT);

        for(Map.Entry<String, FieldDeserializer> entry : deserializers.entrySet()) {
            String error = entry.getValue().getValidator().postValidate(fieldValues.get(entry.getKey()));
            if(error != null) {
                throw new JsonParseException(parser, "Validation failed for field '%s'. ".formatted(entry.getKey()) + error);
            }
        }

        return parsedJsonConsumer.apply(new ParsedJson(fieldValues));
    }
}
