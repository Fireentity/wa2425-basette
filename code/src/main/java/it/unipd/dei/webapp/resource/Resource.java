package it.unipd.dei.webapp.resource;

import java.io.IOException;
import java.io.OutputStream;

/**
 * A generic interface representing a resource that can be serialized into JSON.
 * <p>
 * Used in REST APIs to provide a unified method for converting
 * resource representations (like game boards, moves, users, etc.) into JSON format
 * for HTTP responses.
 * </p>
 *
 * <p>
 * Implementations of this interface must define how they convert themselves into
 * a valid JSON representation, written to the provided {@link OutputStream}.
 * </p>
 */
public interface Resource {

    /**
     * Converts this resource into a JSON representation and writes it to the provided output stream.
     *
     * @param out the {@link OutputStream} to which the JSON data should be written
     * @throws IOException if any I/O error occurs during the conversion or writing process
     */
    void toJSON(OutputStream out) throws IOException;
}