package it.unipd.dei.webapp.rest.resources.implementation;

import com.fasterxml.jackson.core.JsonParseException;
import it.unipd.dei.webapp.dao.implementation.InsertUserDAO;
import it.unipd.dei.webapp.resource.entities.Actions;
import it.unipd.dei.webapp.resource.requests.RegisterRequest;
import it.unipd.dei.webapp.rest.resources.AbstractRR;
import it.unipd.dei.webapp.rest.resources.ParsedRoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePatternBuilder;
import it.unipd.dei.webapp.util.ResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Handles the REST endpoint for user registration.
 * <p>
 * This class processes a POST request containing user credentials in JSON format,
 * validates them using regex patterns, and attempts to register the user in the database
 * using {@link InsertUserDAO}.
 * </p>
 *
 * <p>
 * On successful registration, it responds with HTTP 200 and a success message. If the input
 * is invalid or an unexpected error occurs, appropriate error responses are returned.
 * </p>
 */
public final class RegisterRR extends AbstractRR {

    private final int SESSION_TIMEOUT = 60 * 60 * 2;

    /**
     * The URL pattern to which this resource responds: <code>/auth/register</code>.
     */
    public static final RoutePattern URL_PATTERN = RoutePatternBuilder.create()
            .fixed("auth")
            .fixed("register")
            .build();

    /**
     * Constructs a new {@code RegisterRR} to handle a registration request.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the database connection.
     */
    public RegisterRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super("REGISTER", req, res, con);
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
        ResponseUtil.sendBadRequest("Wrong uri format", "EUR20", message, LOGGER, res);
    }


    /**
     * Executes the logic to handle user registration.
     * <ul>
     *   <li>Parses the registration request from the input stream</li>
     *   <li>Validates the email and password formats</li>
     *   <li>Inserts the user into the database using {@link InsertUserDAO}</li>
     *   <li>Sends an appropriate JSON response based on the outcome</li>
     * </ul>
     */
    private void process(ParsedRoutePattern parsedRoutePattern) throws IOException {
        try {
            // Parse the JSON input to extract the registration information.
            RegisterRequest registerRequest = RegisterRequest.fromJSON(req.getInputStream());
            String email = registerRequest.getEmail();
            String password = registerRequest.getPassword();

            // Register the new user
            Integer userId = new InsertUserDAO(con, password, email).access().getOutputParam();
            if (userId == null) {
                ResponseUtil.sendConflict("Request generated a conflict", "EUR10", "Email already registered.", LOGGER, res);
                return;
            }


            //TODO: user needs a username so i can store in the session and do cutsy greetings
            HttpSession session = req.getSession();
            session.setAttribute("userId", userId);
            session.setAttribute("email", email);
            //session.setAttribute("username", );
            session.setMaxInactiveInterval(SESSION_TIMEOUT);

            ResponseUtil.sendSuccess("User registered successfully.", LOGGER, res);
        } catch (JsonParseException e) {
            ResponseUtil.sendBadRequest("Wrong request format", "EUR05", e.getOriginalMessage(), LOGGER, res);
        } catch (SQLException e) {
            ResponseUtil.sendInternalServerError(
                    "Unable to execute action %s".formatted(Actions.MOVE_TILE),
                    "EUR15",
                    "Database error while executing request, please contact the system administrator to report this error.",
                    e,
                    LOGGER,
                    res);
        }
    }
}
