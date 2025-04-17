package it.unipd.dei.webapp.resource.requests;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import it.unipd.dei.webapp.parser.ParsedJson;
import it.unipd.dei.webapp.parser.ResourceJsonParser;
import it.unipd.dei.webapp.resource.AbstractResource;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Represents a registration request submitted by a client.
 * <p>
 * Contains the user's email and password, and provides utility methods for
 * JSON deserialization and serialization used in REST APIs.
 * </p>
 */
public class RegisterRequest extends AbstractResource {

    /**
     * Regex to validate the password. Requires at least one uppercase letter, one digit,
     * and a minimum length of 8 characters.
     */
    private static final String REGEX_PSW = "^(?=.*[A-Z])(?=.*[0-9]).{8,}$";

    /**
     * Regex to validate the email address (used as username). Ensures standard email format.
     */
    private static final String REGEX_USERNAME = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

    /**
     * JSON parser for converting between {@code RegisterRequest} objects and JSON.
     */
    public static final ResourceJsonParser<RegisterRequest> PARSER = new ResourceJsonParser<>(RegisterRequest::create)
            .addRegexStringNotNull("email", REGEX_USERNAME, RegisterRequest::getEmail)
            .addRegexStringNotNull("password", REGEX_PSW, RegisterRequest::getPassword);

    /**
     * The email address submitted for registration.
     */
    private final String email;

    /**
     * The password submitted for registration.
     */
    private final String password;

    /**
     * Constructs a {@code RegisterRequest} object with the specified email and password.
     *
     * @param email    the email of the registering user
     * @param password the password for the new user
     */
    public RegisterRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    /**
     * Factory method used for JSON deserialization.
     *
     * @param json the parsed JSON object
     * @return a new {@code RegisterRequest} instance
     */
    private static RegisterRequest create(ParsedJson json) {
        return new RegisterRequest(
                json.get("email"),
                json.get("password")
        );
    }

    /**
     * Returns the email provided in the registration request.
     *
     * @return the user's email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Returns the password provided in the registration request.
     *
     * @return the user's password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Reads a {@code RegisterRequest} object from an input stream containing JSON.
     *
     * @param in the input stream with JSON data
     * @return a {@code RegisterRequest} object
     * @throws IOException if parsing fails
     */
    public static RegisterRequest fromJSON(InputStream in) throws IOException {
        try (JsonParser parser = JSON_FACTORY.createParser(in)) {
            return PARSER.fromJson(parser);
        }
    }


    /**
     * Serializes this {@code RegisterRequest} to JSON and writes it to the output stream.
     *
     * @param out the output stream to write the JSON to
     * @throws IOException if serialization fails
     */
    @Override
    protected void writeJSON(OutputStream out) throws IOException {
        try (JsonGenerator generator = JSON_FACTORY.createGenerator(out)) {
            PARSER.toJson(this, generator);
        }
    }
}