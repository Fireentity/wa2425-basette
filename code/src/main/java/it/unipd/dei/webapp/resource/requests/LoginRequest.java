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
 * Represents the login request body sent by the client during user authentication.
 * <p>
 * This class encapsulates the user's email and password and provides functionality
 * for JSON deserialization and serialization. Used in REST endpoints
 * for login functionality.
 * </p>
 */
public class LoginRequest extends AbstractResource {

    /**
     * A JSON parser for creating and serializing {@code LoginRequest} objects.
     */
    public static final ResourceJsonParser<LoginRequest> PARSER = new ResourceJsonParser<>(LoginRequest::create)
            .addStringNotNull("email", LoginRequest::getEmail)
            .addStringNotNull("password", LoginRequest::getPassword);

    /**
     * The email address of the user attempting to log in.
     */
    private final String email;

    /**
     * The password of the user attempting to log in.
     */
    private final String password;

    /**
     * Constructs a new {@code LoginRequest} instance.
     *
     * @param email    the email of the user
     * @param password the password of the user
     */
    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    /**
     * Factory method used by the JSON parser to create a {@code LoginRequest} object.
     *
     * @param json the parsed JSON object
     * @return a new {@code LoginRequest} instance
     */
    private static LoginRequest create(ParsedJson json) {
        return new LoginRequest(
                json.get("email"),
                json.get("password")
        );
    }

    /**
     * Returns the email associated with this login request.
     *
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Returns the password associated with this login request.
     *
     * @return the password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Deserializes a {@code LoginRequest} object from a JSON input stream.
     *
     * @param in the input stream containing JSON data
     * @return a {@code LoginRequest} object
     * @throws IOException if deserialization fails
     */
    public static LoginRequest fromJSON(InputStream in) throws IOException {
        try (JsonParser parser = JSON_FACTORY.createParser(in)) {
            return PARSER.fromJson(parser);
        }
    }

    /**
     * Serializes this {@code LoginRequest} object to JSON and writes it to the provided output stream.
     *
     * @param out the output stream to write to
     * @throws IOException if serialization fails
     */
    @Override
    protected void writeJSON(OutputStream out) throws IOException {
        try (JsonGenerator generator = JSON_FACTORY.createGenerator(out)) {
            PARSER.toJson(this, generator);
        }
    }
}