package it.unipd.dei.webapp.rest.resources;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class for handling URL patterns with placeholders.
 * For example, a pattern "/replay/{matchId}" is converted to a regex that captures the matchId.
 */
public class RoutePattern {

    private static final Pattern PARAMETER_PATTERN = Pattern.compile("\\{([^}]+)}");
    private final List<String> paramNames = new ArrayList<>();
    private final Pattern pattern;

    public RoutePattern(String routePattern) {
        String computedPattern = routePattern;
        Matcher matcher = PARAMETER_PATTERN.matcher(routePattern);
        while (matcher.find()) {
            String paramName = matcher.group(1);
            paramNames.add(paramName);
            computedPattern = computedPattern.replace("{" + paramName + "}", "(\\w+)");
        }


        this.pattern = Pattern.compile(computedPattern);
    }

    private Map<String, String> getPropertiesMap(String url) {
        Map<String, String> properties = new HashMap<>();

        Matcher matcher = pattern.matcher(url);
        if (!matcher.find()) {
            return Map.of();
        }

        // Iterate through groups avoiding group 0 (entire match)
        for (int i = 0; i < matcher.groupCount(); i++) {
            properties.put(paramNames.get(i), matcher.group(i+1));
        }

        return properties;
    }

    /**
     * Instantiates a ParsedUrl object for the given URL.
     *
     * @param url the concrete URL (e.g. "/replay/12345")
     * @return a new ParsedUrl instance which caches the extracted properties.
     */
    public ParsedRoutePattern parse(String url) {
        return new ParsedRoutePattern(getPropertiesMap(url));
    }
}
