package it.unipd.dei.webapp.parser.validator;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import it.unipd.dei.webapp.parser.JsonType;
import it.unipd.dei.webapp.util.JsonUtil;

import java.io.IOException;

public class NumberRangeValidator implements Validator {
    private final PrimitiveValidator genericValueValidator;
    private final double max;
    private final double min;
    private final JsonType type;

    public NumberRangeValidator(boolean nullable, double max, double min, JsonType type) {
        this.genericValueValidator = PrimitiveValidator.numberValidator(nullable);
        this.max = max;
        this.min = min;
        this.type = type;
    }

    @Override
    public String validate(JsonToken currentJsonToken, JsonParser jsonParser) throws IOException {

        String error = genericValueValidator.validate(currentJsonToken, jsonParser);
        if (error != null) {
            return error;
        }

        double instance = JsonUtil.parse(type,jsonParser);
        if (max >= instance && min <= instance) {
            return null;
        }
        return "The value does not belong to range [%.2f%n, %.2f%n].".formatted(min, max);
    }

    @Override
    public String postValidate(Object fieldValue) {
        return genericValueValidator.postValidate(fieldValue);
    }
}
