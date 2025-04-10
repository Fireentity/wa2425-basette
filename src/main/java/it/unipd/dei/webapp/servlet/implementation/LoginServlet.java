package it.unipd.dei.webapp.servlet.implementation;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import it.unipd.dei.webapp.servlet.LogContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Servlet responsible for handling user login requests.
 * <p>
 * This servlet is mapped to the {@code /login} endpoint and handles {@code POST} requests.
 * It sets logging context data (IP address and requested URI), and then delegates the login
 * logic to {@link #loginOperations(HttpServletRequest, HttpServletResponse)}.
 * </p>
 *
 * <p>
 * Actual authentication logic is expected to be implemented inside {@code loginOperations()}.
 * </p>
 *
 * @see AbstractDatabaseServlet
 * @see LogContext
 */
public class LoginServlet extends AbstractDatabaseServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LogContext.setIPAddress(request.getRemoteAddr());
        LogContext.setResource(request.getRequestURI());
        loginOperations(request, response);
    }

    public void loginOperations(HttpServletRequest request, HttpServletResponse response) throws IOException {


    }
}
