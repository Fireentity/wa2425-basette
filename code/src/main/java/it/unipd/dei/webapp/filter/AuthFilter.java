package it.unipd.dei.webapp.filter;

import it.unipd.dei.webapp.servlet.LogContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Servlet filter that ensures a user session exists before allowing access to protected resources.
 * <p>
 * This filter checks whether the current HTTP session is active. If not, it redirects
 * the user to the login page (<code>/login</code>). If the session exists, the request is passed along the chain.
 * </p>
 *
 * <p>
 * It also temporarily sets the client's IP address in the logging context (via {@link LogContext})
 * to enhance logging traceability, and removes it immediately afterward.
 * </p>
 *
 * <p>
 * This filter is commonly used to protect frontend or servlet-based views that don't
 * require deep access control, but still enforce session-based authentication.
 * </p>
 */
public class AuthFilter extends HttpFilter {

    /**
     * Processes the incoming HTTP request to ensure an active user session.
     * <p>
     * If the session is missing, the user is redirected to the login page. Otherwise,
     * the request is forwarded through the filter chain.
     * </p>
     *
     * @param request  the HTTP request.
     * @param response the HTTP response.
     * @param chain    the filter chain to continue processing the request.
     * @throws IOException      if an I/O error occurs during filtering.
     * @throws ServletException if an internal servlet error occurs.
     */
    @Override
    protected void doFilter(HttpServletRequest request,
                            HttpServletResponse response,
                            FilterChain chain) throws IOException, ServletException {
        // Add IP address to logging context
        LogContext.setIPAddress(request.getRemoteAddr());

        // Check for an active session
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/html/login.html");
            return;
        }

        // Clean up IP context and proceed
        LogContext.removeIPAddress();
        chain.doFilter(request, response);
    }
}
