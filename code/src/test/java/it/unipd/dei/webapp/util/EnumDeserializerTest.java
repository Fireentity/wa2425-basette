package it.unipd.dei.webapp.util;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import it.unipd.dei.webapp.parser.FieldDeserializer;
import it.unipd.dei.webapp.parser.deserializer.EnumDeserializer;
import it.unipd.dei.webapp.parser.validator.EnumValidator;
import it.unipd.dei.webapp.parser.validator.Validator;
import org.junit.Assert;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;

public class EnumDeserializerTest {

    public enum Day { MON, TUE, WED }

    @Test
    public void testEnumDeserialization() throws IOException {
        String json = "\"TUE\"";
        JsonFactory factory = new JsonFactory();
        JsonParser parser = factory.createParser(json);
        parser.nextToken();  // VALUE_STRING

        Validator validator = new EnumValidator<>(Day.class, false);
        FieldDeserializer deserializer = new EnumDeserializer<>("day", Day.class, validator);
        Object result = deserializer.fromJson(parser);
        assertEquals(Day.TUE, result);
    }
}
