package it.unipd.dei.webapp.resource;

import java.sql.Timestamp;

public record Match(
        int id,
        Timestamp createdAt,
        Timestamp updatedAt,
        boolean finished,
        int startConfigurationId,
        int userId
) {}
