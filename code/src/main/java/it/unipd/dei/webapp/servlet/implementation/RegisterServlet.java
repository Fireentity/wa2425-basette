package it.unipd.dei.webapp.servlet.implementation;

import it.unipd.dei.webapp.dao.implementation.InsertUserDAO;
import it.unipd.dei.webapp.resource.entities.Message;
import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import it.unipd.dei.webapp.servlet.LogContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.SQLException;

/**
 * Servlet that handles user registration.
 *
 * <p>
 * Expects a POST request to "/register" with two parameters:
 * <ul>
 *   <li><code>email</code> – the user's email address</li>
 *   <li><code>password</code> – the user's password</li>
 * </ul>
 * On successful registration a JSON message is returned.
 * </p>
 */
public final class RegisterServlet extends AbstractDatabaseServlet {

    /**
     * Media type for JSON responses with UTF-8 encoding.
     */
    private static final String JSON_UTF_8_MEDIA_TYPE = "application/json; charset=utf-8";

    private static final String VIEW_REGISTER = "/WEB-INF/views/register.jsp";

    @Override protected void doGet(HttpServletRequest req,
                                   HttpServletResponse res)
            throws ServletException, IOException {
        req.getRequestDispatcher(VIEW_REGISTER).forward(req, res);
    }

    /**
     * Handles an incoming HTTP POST request and delegates to {@link #processRegister(HttpServletRequest, HttpServletResponse)}.
     * Also sets up logging and handles unexpected errors.
     *
     * @param req the {@link HttpServletRequest} object containing client request data
     * @param res the {@link HttpServletResponse} object for sending the response
     * @throws IOException if an I/O error occurs while handling the request
     */
    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse res)
            throws IOException {

        //TODO: actually the entire post method might be useless here knowing that the auth handles the registration hmmmm
        LogContext.setIPAddress(req.getRemoteAddr());
        final OutputStream out = res.getOutputStream();
        try {
            if (processRegister(req, res)) {
                return;
            }
            Message m = new Message("Unknown resource requested.", "E4A6", "Requested resource is " + req.getRequestURI());
            res.setStatus(HttpServletResponse.SC_NOT_FOUND);
            res.setContentType(JSON_UTF_8_MEDIA_TYPE);
            m.toJSON(out);
        } catch (Throwable t) {
            LOGGER.error("Unexpected error while processing registration.", t);
            Message m = new Message("Unexpected error during registration.", "E5A1", t.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(out);
        } finally {
            if (out != null) {
                out.flush();
                out.close();
            }
            LogContext.removeIPAddress();
        }

    }


    /**
     * Processes the registration request.
     *
     * <p>
     * Expects a POST request to "/register" with parameters "email" and "password".
     * Returns a success message upon successful registration.
     * </p>
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @return true if the request was processed; false otherwise.
     * @throws Exception if an error occurs during processing.
     */
    private boolean processRegister(final HttpServletRequest req, final HttpServletResponse res) throws Exception {
        final String method = req.getMethod();
        String path = req.getRequestURI();
        LOGGER.info("Processing registration request for URI: {}", path);
        Message m = null;

        if (!path.endsWith("register")) {
            return false;
        }

        //TODO: this is unnecessary
        if (!"POST".equalsIgnoreCase(method)) {
            m = new Message("Unsupported operation for URI /register.", "E4A5", "Requested operation " + method);
            res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            m.toJSON(res.getOutputStream());
            return true;
        }

        // Retrieve parameters from the request.
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            m = new Message("Email and password must be provided.", "E400", "Missing fields.");
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());
            return true;
        }

        try {
            // Create a new User record.
            // Insert the new user using InsertUserDAO.
            new InsertUserDAO(getConnection(),  email, password).access();
        } catch (SQLException sqle) {
            LOGGER.error("Database error while registering the user.", sqle);
            m = new Message("Database error while registering the user.", "E5A1", sqle.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
            return true;
        }

        // Registration successful.
        m = new Message("User registered successfully.");
        res.setStatus(HttpServletResponse.SC_OK);
        m.toJSON(res.getOutputStream());
        return true;
    }
}
