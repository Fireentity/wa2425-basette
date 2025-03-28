package it.unipd.dei.webapp.resource;

public record User(
        Integer id,
        String email,
        String password
) {}
