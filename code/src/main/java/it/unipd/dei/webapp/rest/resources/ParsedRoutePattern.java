package it.unipd.dei.webapp.rest.resources;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

public class ParsedRoutePattern {
    private final Map<String, String> parameters;
    private final HttpServletRequest req;

    /**
     * Constructs a ParsedUrl instance.
     *
     * @param parameters a map of properties extracted from the URL.
     */
    public ParsedRoutePattern(Map<String, String> parameters, HttpServletRequest req) {
        this.parameters = parameters;
        this.req = req;
    }

    public Integer getIntUriParam(String paramName) {
        String value = parameters.get(paramName);
        if (value == null) {
            return null;
        }
        return Integer.parseInt(value);
    }

    public Integer getIntQueryParam(String paramName) {
        String value = req.getParameter(paramName);
        if (value == null) {
            return null;
        }
        return Integer.parseInt(value);
    }

    public String getStringQueryParam(String paramName) {
        return req.getParameter(paramName);
    }

    public HttpServletRequest getReq() {
        return req;
    }
}
