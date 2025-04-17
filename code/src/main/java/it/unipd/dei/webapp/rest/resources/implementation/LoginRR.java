package it.unipd.dei.webapp.rest.resources.implementation;

import com.fasterxml.jackson.core.JsonParseException;
import it.unipd.dei.webapp.dao.implementation.UserLoginDAO;
import it.unipd.dei.webapp.resource.entities.Actions;
import it.unipd.dei.webapp.resource.entities.User;
import it.unipd.dei.webapp.resource.requests.LoginRequest;
import it.unipd.dei.webapp.rest.resources.AbstractRR;
import it.unipd.dei.webapp.rest.resources.RoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePatternBuilder;
import it.unipd.dei.webapp.util.ResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Handles the REST endpoint for authenticating users.
 * <p>
 * This class processes POST requests to the <code>/auth/login</code> endpoint,
 * verifies the user's credentials, and initiates a session on successful authentication.
 * </p>
 * <p>
 * On success, a {@link it.unipd.dei.webapp.resource.entities.Message} confirming login is returned. On failure,
 * an appropriate error response is generated.
 * </p>
 */
public final class LoginRR extends AbstractRR {

    /**
     * The URL pattern this resource responds to.
     */
    public static final RoutePattern URL_PATTERN = RoutePatternBuilder.create()
            .fixed("auth")
            .fixed("login")
            .build();

    /**
     * Creates a new {@code LoginRR} to handle a login request.
     *
     * @param req the HTTP request containing login credentials.
     * @param res the HTTP response used to send back the result.
     * @param con the database connection used for verifying credentials.
     */
    public LoginRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super(Actions.LOGIN, req, res, con);
    }

    /**
     * Processes the HTTP POST login request.
     * <ul>
     *     <li>Parses the request body to extract login credentials.</li>
     *     <li>Validates the email and password.</li>
     *     <li>Uses {@link UserLoginDAO} to authenticate the user.</li>
     *     <li>On success, sets a session attribute and sends a success message.</li>
     *     <li>On failure, sends an appropriate error message.</li>
     * </ul>
     *
     * @throws IOException if an input/output error occurs while processing the request or writing the response.
     */
    @Override
    protected void doServe() throws IOException {
        try {
            LoginRequest loginRequest = LoginRequest.fromJSON(req.getInputStream());
            String username = loginRequest.getEmail();
            String password = loginRequest.getPassword();

            User user = new UserLoginDAO(con, username, password).access().getOutputParam();
            if (user == null) {
                ResponseUtil.sendUnauthorized("Wrong username or password", LOGGER, res);
                return;
            }

            req.getSession(true).setAttribute("user", user);

            ResponseUtil.sendSuccess("Login successful", LOGGER, res);
        } catch (JsonParseException e) {
            ResponseUtil.sendBadRequest("Wrong request format", "EUL05", e.getOriginalMessage(), LOGGER, res);
        } catch (SQLException e) {
            ResponseUtil.sendInternalServerError(
                    "Unable to execute action %s".formatted(Actions.LOGIN),
                    "EUL10",
                    "Database error while executing request, please contact the system administrator to report this error.",
                    e,
                    LOGGER,
                    res);
        }
    }
}
