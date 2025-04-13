package it.unipd.dei.webapp.filter;

import it.unipd.dei.webapp.dao.implementation.CanAccessMatchDAO;
import it.unipd.dei.webapp.resource.entities.User;
import jakarta.servlet.http.HttpServletRequest;

import java.sql.SQLException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A security filter that verifies whether an authenticated user can access a specific match.
 * <p>
 * This filter intercepts requests containing a match ID in their URI (e.g., <code>/match/{id}</code>)
 * and ensures that the user is authorized to access that match.
 * </p>
 *
 * <p>
 * It extends {@link AbstractAuthenticatedDatabaseFilter}, which ensures the user is authenticated
 * and provides access to the database connection.
 * </p>
 *
 * <p>
 * If the match ID is found and valid, {@link CanAccessMatchDAO} is used to check access rights.
 * If the URI does not contain a match ID, the request is allowed by default.
 * </p>
 */
public class MatchFilter extends AbstractAuthenticatedDatabaseFilter {

    /**
     * Regular expression pattern used to extract the match ID from the request URI.
     * Matches URIs of the form <code>/match/{matchId}</code>.
     */
    private static final Pattern MATCH_URI_PATTERN = Pattern.compile("/match/(\\w+)");

    /**
     * Performs match-specific access validation.
     * <p>
     * If the URI contains a match ID, the method validates that the current user has access to it
     * using {@link CanAccessMatchDAO}. If no match ID is found, the request is allowed.
     * Based on our project choice, we decided to not hide any get request for any match information of any user.
     * Anyone can access any match data of any user. Only POST requests are filtered (each user can modify only its matches)
     * </p>
     *
     * @param req  the HTTP request.
     * @param user the currently authenticated user.
     * @return {@code true} if the request should proceed; {@code false} otherwise.
     * @throws SQLException if a database access error occurs.
     */
    @Override
    protected boolean filterOut(HttpServletRequest req, User user) throws SQLException {
        if(req.getMethod().equalsIgnoreCase("GET")) {
            return false;
        }

        Matcher matcher = MATCH_URI_PATTERN.matcher(req.getRequestURI());
        if (!matcher.find()) {
            return false; // URI does not reference a specific match; allow it
        }

        try {
            int matchId = Integer.parseInt(matcher.group(1));
            return !(new CanAccessMatchDAO(getConnection(), matchId, user.id()).access().getOutputParam());
        } catch (NumberFormatException e) {
            return true; // Invalid match ID format; deny access
        }
    }
}
