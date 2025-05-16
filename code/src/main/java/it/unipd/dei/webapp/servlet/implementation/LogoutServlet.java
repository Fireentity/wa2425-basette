package it.unipd.dei.webapp.servlet.implementation;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Servlet for handling user logout requests.
 * <p>
 * This servlet invalidates the user's session, effectively logging them out
 * and removing their authentication state.
 * </p>
 */
public class LogoutServlet extends AbstractDatabaseServlet {

    /**
     * Handles the GET request for logging out a user.
     * <p>
     * Invalidates the current session and redirects the user to the home page.
     * </p>
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @throws ServletException if a servlet-specific error occurs.
     * @throws IOException if an I/O error occurs.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session != null) {
            // Log the user logout if desired
            if (session.getAttribute("user") != null) {
                LOGGER.info("User logged out: {}", session.getAttribute("user"));
            }
            // Invalidate the session
            session.invalidate();
        }

        // Redirect to home page
        res.sendRedirect(req.getContextPath() + "/home");
    }
}