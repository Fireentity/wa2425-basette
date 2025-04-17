package it.unipd.dei.webapp.rest.resources.implementation;

import com.fasterxml.jackson.core.JsonParseException;
import it.unipd.dei.webapp.dao.implementation.StartMatchDAO;
import it.unipd.dei.webapp.resource.config.BoardConfig;
import it.unipd.dei.webapp.resource.config.BoardMapConfig;
import it.unipd.dei.webapp.resource.entities.Actions;
import it.unipd.dei.webapp.resource.entities.Board;
import it.unipd.dei.webapp.resource.entities.Match;
import it.unipd.dei.webapp.resource.entities.User;
import it.unipd.dei.webapp.resource.requests.StartMatchRequest;
import it.unipd.dei.webapp.rest.resources.AbstractRR;
import it.unipd.dei.webapp.rest.resources.ParsedRoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePatternBuilder;
import it.unipd.dei.webapp.util.ResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Handles the REST resource for starting a new Klotski match.
 * <p>
 * This class processes POST requests containing a {@link StartMatchRequest} and
 * initializes a new game board for the user based on a selected configuration.
 * </p>
 * <p>
 * This resource responds to a POST request at the following endpoint:
 * <code>/protected/match</code>.
 * </p>
 * <p>
 * If successful, a {@link Board} object is returned in the response body.
 * </p>
 */
public class StartMatchRR extends AbstractRR {

    public static final RoutePattern URL_PATTERN = RoutePatternBuilder.create()
            .fixed("protected")
            .fixed("match")
            .build();

    /**
     * Helper class that provides access to predefined board configurations mapped by name.
     */
    private final BoardMapConfig boardMapConfig;

    /**
     * Creates a new {@code StartMatchRR}.
     *
     * @param req            the HTTP request
     * @param res            the HTTP response
     * @param con            the database connection
     * @param boardMapConfig configuration map for starting boards
     */
    public StartMatchRR(HttpServletRequest req,
                        HttpServletResponse res,
                        Connection con,
                        BoardMapConfig boardMapConfig) {
        super(Actions.START_MATCH, req, res, con);
        this.boardMapConfig = boardMapConfig;
    }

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
        ResponseUtil.sendBadRequest("Wrong uri format", "EMM05", message, LOGGER, res);
    }

    /**
     * Executes the logic to initialize a new game match for the authenticated user.
     * <p>
     * It reads the configuration name from the request body, fetches the matching
     * board settings, and creates a new board and match entry in the database.
     * </p>
     */
    private void process(ParsedRoutePattern uri) throws IOException {
        try {
            // Parse the matchId from the request URI.
            StartMatchRequest request = StartMatchRequest.fromJSON(this::onError, req.getInputStream());
            BoardConfig config = boardMapConfig.getBoard(request.getConfiguration()).orElseThrow();
            User user = (User) req.getSession(true).getAttribute("user");

            // Use ResetDAO to reset the board for the specified match.
            Match match = new StartMatchDAO(con, config, user.id()).access().getOutputParam();

            if (match == null) {
                throw new IllegalStateException("Unable to create match, StartMatchDAO returned null");
            }

            ResponseUtil.sendSuccess("Match created successfully with id %d".formatted(match.getId()), LOGGER, res);
        } catch (SQLException e) {
            ResponseUtil.sendInternalServerError(
                    "Unable to execute action %s".formatted(Actions.START_MATCH),
                    "EMM10",
                    "Database error while executing request, please contact the system administrator to report this error.",
                    e,
                    LOGGER,
                    res);
        } catch(JsonParseException e) {
            ResponseUtil.sendBadRequest("Wrong request format", "EMM10",e.getOriginalMessage(), LOGGER, res);
        }
    }
}