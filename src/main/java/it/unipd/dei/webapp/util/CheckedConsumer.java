package it.unipd.dei.webapp.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@FunctionalInterface
public interface CheckedConsumer {
    void run(HttpServletRequest req, HttpServletResponse res, String resourceSpecificURI) throws Exception;
}
