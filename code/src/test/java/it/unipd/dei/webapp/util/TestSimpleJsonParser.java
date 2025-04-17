package it.unipd.dei.webapp.util;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import it.unipd.dei.webapp.parser.ParsedJson;
import it.unipd.dei.webapp.parser.ResourceJsonParser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Map;

public class TestSimpleJsonParser {
    private static final Logger LOGGER = LogManager.getLogger(TestSimpleJsonParser.class);
    private static final JsonFactory JSON_FACTORY = new JsonFactory();

    public static void main(String[] args) throws IOException {
        // Test parsing into a record type.
        String recordJson = "{\"name\": \"Alice\", \"age\": 30, \"map\": {\"key\": \"value\"}, \"map2\": {\"key\": 400}, \"map3\": {\"key\": {\"data\": \"dataValue\"}}}";
        Person person = Person.fromJson(recordJson);
        System.out.println(person.toJson());
    }

    public record Person(
            String name,
            int age,
            Map<String, String> map,
            Map<String, Integer> map2,
            Map<String, PersonData> map3
    ) {
        private static final ResourceJsonParser<Person> PARSER = new ResourceJsonParser<>(Person::create)
                .addStringNotNull("name", Person::name)
                .addIntNotNull("age", Person::age)
                .addStringMapNotNull("map", Person::map)
                .addIntMapNotNull("map2", Person::map2)
                .addObjectMapNotNull("map3", PersonData.PARSER, Person::map3);


        public static Person fromJson(String json) throws IOException {
            try (JsonParser parser = JSON_FACTORY.createParser(json)) {
                return PARSER.fromJson(parser);
            }
        }

        public String toJson() throws IOException {
            try (StringWriter writer = new StringWriter();
                 JsonGenerator generator = JSON_FACTORY.createGenerator(writer)) {
                PARSER.toJson(this, generator);
                generator.flush();
                return writer.toString();
            }
        }

        @Override
        public String toString() {
            return "Person{" +
                    "name='" + name + '\'' +
                    ", age=" + age +
                    ", map=" + map +
                    ", map2=" + map2 +
                    ", map3=" + map3 +
                    '}';
        }

        private static Person create(ParsedJson json) {
            return new Person(
                    json.get("name"),
                    json.get("age"),
                    json.get("map"),
                    json.get("map2"),
                    json.get("map3")
            );
        }
    }

    public record PersonData(String data) {
        public static final ResourceJsonParser<PersonData> PARSER = new ResourceJsonParser<>(PersonData::create)
                .addStringNotNull("data", PersonData::data);

        private static PersonData create(ParsedJson json) {
            return new PersonData(json.get("data"));
        }

        @Override
        public String toString() {
            return "PersonData{" +
                    "data='" + data + '\'' +
                    '}';
        }
    }
}
