package it.unipd.dei.webapp.resource.entities;

/**
 * Represents a user of the Klotski game application.
 * <p>
 * This is implemented as a Java record, which provides an immutable data structure
 * with built-in implementations of equals, hashCode, and toString.
 * </p>
 *
 * @param id       the unique ID of the user
 * @param email    the user's email address
 * @param password the user's password (stored or processed in hashed form)
 */
public record User(
        Integer id,
        String email,
        String password
) {}
