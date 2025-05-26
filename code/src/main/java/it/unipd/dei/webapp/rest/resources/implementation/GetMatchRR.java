package it.unipd.dei.webapp.rest.resources.implementation;

import it.unipd.dei.webapp.dao.implementation.GetMatchDAO;
import it.unipd.dei.webapp.dao.implementation.GetMatchesDAO;
import it.unipd.dei.webapp.dao.tables.MatchTable;
import it.unipd.dei.webapp.exceptions.UserNotFoundException;
import it.unipd.dei.webapp.resource.entities.Actions;
import it.unipd.dei.webapp.resource.entities.Match;
import it.unipd.dei.webapp.resource.entities.ResourceList;
import it.unipd.dei.webapp.rest.resources.AbstractRR;
import it.unipd.dei.webapp.rest.resources.ParsedRoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePatternBuilder;
import it.unipd.dei.webapp.util.ResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Handles the REST endpoint for retrieving paginated matches associated with a specific user.
 * <p>
 * This resource handles a GET request at the endpoint pattern <code>/protected/user/{userId}/match</code>.
 * It expects query parameters <code>pageNumber</code> and <code>pageSize</code> for pagination.
 * </p>
 * <p>
 * On success, it returns a list of {@link Match} instances in JSON format.
 * </p>
 */
public class GetMatchRR extends AbstractRR {

    /**
     * The URL pattern this resource responds to.
     */
    public static final RoutePattern URL_PATTERN = RoutePatternBuilder.create()
            .fixed("protected")
            .fixed("match")
            .uriParamInt("matchId")
            .build();

    /**
     * Constructs a new {@code GetMatchesRR} to process a request for retrieving matches of a user.
     *
     * @param req the HTTP request object containing user ID and query parameters.
     * @param res the HTTP response object used to return data or error.
     * @param con the database connection used for DAO operations.
     */
    public GetMatchRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super(Actions.GET_MATCHES, req, res, con);
    }

    /**
     * Processes the HTTP GET request to retrieve paginated matches of a specific user.
     * <ul>
     *     <li>Extracts the user ID from the request URI.</li>
     *     <li>Reads pagination info from query parameters.</li>
     *     <li>Retrieves match data from the database via {@link GetMatchesDAO}.</li>
     *     <li>Responds with a JSON array of {@link Match} objects.</li>
     * </ul>
     *
     * @throws IOException if an input/output error occurs during request processing.
     */
    @Override
    protected void doServe() throws IOException {
        URL_PATTERN.checkedParse(
                req.getRequestURI(),
                req,
                this::process,
                this::onError
        );
    }

    private void onError(String message) {
        ResponseUtil.sendBadRequest("Wrong uri format", "EUM05", message, LOGGER, res);
    }

    private void process(ParsedRoutePattern uri) throws IOException {
        int matchId = uri.getIntUriParam("matchId");

        try {

            Match match = new GetMatchDAO(con, matchId).access().getOutputParam();

            try (OutputStream out = res.getOutputStream()) {
                res.setStatus(HttpServletResponse.SC_OK);
                match.toJSON(out);
            }
        } catch (SQLException e) {
            if (e.getCause() instanceof UserNotFoundException) {
                ResponseUtil.sendResourceNotFound("Resource not found",
                        "EUM10",//TODO create a new error
                        e.getCause().getMessage(),
                        LOGGER,
                        res);
                return;
            }

            ResponseUtil.sendInternalServerError(
                    "Unable to execute action %s".formatted(Actions.GET_MATCHES),
                    "EUM15",
                    "Database error while executing request, please contact the system administrator to report this error.",
                    e,
                    LOGGER,
                    res);
        }
    }
}
