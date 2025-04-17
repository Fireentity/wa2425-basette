package it.unipd.dei.webapp.filter;

import it.unipd.dei.webapp.resource.entities.User;
import it.unipd.dei.webapp.servlet.LogContext;
import it.unipd.dei.webapp.util.ResponseUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.message.StringFormatterMessageFactory;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Abstract filter that ensures the request is authenticated and provides access to a database connection.
 * <p>
 * Subclasses implement {@link #filterOut(HttpServletRequest, User)} to define additional request checks.
 * This base class handles:
 * <ul>
 *     <li>Retrieving a {@link User} from session</li>
 *     <li>Setting/removing IP logging context</li>
 *     <li>Connecting to a {@link DataSource} via JNDI</li>
 *     <li>Dispatching or rejecting requests based on authentication and subclass checks</li>
 * </ul>
 */
public abstract class AbstractAuthenticatedDatabaseFilter extends HttpFilter {

    /**
     * Logger for diagnostic and error messages.
     */
    protected static final Logger LOGGER = LogManager.getLogger(AbstractAuthenticatedDatabaseFilter.class,
            StringFormatterMessageFactory.INSTANCE);

    /**
     * The JNDI-injected database connection pool.
     */
    private DataSource ds;

    /**
     * Initializes the filter and acquires the JNDI connection pool for database access.
     *
     * @param config the filter configuration provided by the servlet container.
     * @throws ServletException if the DataSource cannot be retrieved.
     */
    @Override
    public void init(FilterConfig config) throws ServletException {
        try {
            InitialContext cxt = new InitialContext();
            ds = (DataSource) cxt.lookup("java:/comp/env/jdbc/klotski");

            LOGGER.info("Connection pool to the database successfully acquired.");
        } catch (NamingException e) {
            ds = null;
            LOGGER.error("Unable to acquire the connection pool to the database.", e);
            throw new ServletException("Unable to acquire the connection pool to the database", e);
        }
    }

    /**
     * Executes the filter logic, validating user authentication and performing subclass-defined filtering.
     *
     * @param req   the HTTP request.
     * @param res   the HTTP response.
     * @param chain the filter chain.
     * @throws IOException      if an I/O error occurs during request handling.
     * @throws ServletException if authentication fails or database access causes a failure.
     */
    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        LogContext.setIPAddress(req.getRemoteAddr());

        // This filter is called after the AuthFilter since it checks only for /rest/protected/match resources
        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("user");

        try {
            if (!filterOut(req, user)) {
                chain.doFilter(req, res);
            } else {
                ResponseUtil.sendResourceNotFound("Resource not found",
                        "EGE00",
                        "The requested resource was not found: %s".formatted(req.getRequestURI()),
                        LOGGER,
                        res);
            }
        } catch (SQLException e) {
            LOGGER.error("Unable to perform user check for resource access", e);
        }
    }

    /**
     * Returns a new connection from the configured database connection pool.
     *
     * @return a {@link Connection} to the database.
     * @throws SQLException if unable to retrieve a connection.
     */
    protected Connection getConnection() throws SQLException {
        return ds.getConnection();
    }

    /**
     * Subclasses must implement this to define the logic determining whether the user is authorized for the request.
     *
     * @param req  the HTTP request.
     * @param user the authenticated user.
     * @return {@code true} if the request should be filtered out; {@code false} otherwise.
     * @throws SQLException if a database access error occurs.
     * @throws IOException  if an I/O error occurs.
     */
    protected abstract boolean filterOut(HttpServletRequest req, User user) throws SQLException, IOException;
}
