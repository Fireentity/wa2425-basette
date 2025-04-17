package it.unipd.dei.webapp.parser.validator;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StringRegexValidator implements Validator {
    private final PrimitiveValidator genericValueValidator;
    private final Pattern pattern;

    public StringRegexValidator(String regex, boolean nullable) {
        this.genericValueValidator = PrimitiveValidator.stringValidator(nullable);
        this.pattern = Pattern.compile(regex);
    }

    @Override
    public String validate(JsonToken currentJsonToken, JsonParser jsonParser) throws IOException {

        String error = genericValueValidator.validate(currentJsonToken, jsonParser);
        if (error != null) {
            return error;
        }

        String instance = jsonParser.getValueAsString();
        Matcher matcher = pattern.matcher(instance);
        if (!matcher.matches()) {
            return "The String value does not match the regex pattern.";
        }

        return null;
    }

    @Override
    public String postValidate(Object fieldValue) {
        return genericValueValidator.postValidate(fieldValue);
    }
}
