package it.unipd.dei.webapp.resource.entities;

public record User(
        Integer id,
        String email,
        String password
) {}
