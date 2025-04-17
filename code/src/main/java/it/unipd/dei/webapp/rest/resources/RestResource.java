package it.unipd.dei.webapp.rest.resources;

import java.io.IOException;

/**
 * Defines the contract for all REST resource classes in the application.
 * <p>
 * Implementations of this interface are responsible for handling specific
 * HTTP requests mapped to a REST endpoint. This includes parsing the request,
 * executing the appropriate logic (e.g., interacting with the database),
 * and writing the HTTP response.
 * </p>
 *
 * <p>
 * Typical usage includes implementing this interface in classes that extend
 * {@link AbstractRR}, which provides common request handling utilities.
 * </p>
 */
public interface RestResource {

    /**
     * Serves a REST request.
     *
     * @throws IOException if any error occurs in the client/server communication.
     */
    void serve() throws IOException;

}