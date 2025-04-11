package it.unipd.dei.webapp.filter;

import it.unipd.dei.webapp.resource.entities.User;
import it.unipd.dei.webapp.servlet.LogContext;
import it.unipd.dei.webapp.util.ErrorCode;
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

public abstract class AbstractAuthenticatedDatabaseFilter extends HttpFilter {
    protected static final Logger LOGGER = LogManager.getLogger(AbstractAuthenticatedDatabaseFilter.class, StringFormatterMessageFactory.INSTANCE);

    private DataSource ds;

    @Override
    public void init(FilterConfig config) throws ServletException {
        try {
            InitialContext cxt = new InitialContext();
            ds = (DataSource) cxt.lookup("java:/comp/env/jdbc/klotski");

            LOGGER.info("Connection pool to the database pool successfully acquired.");
        } catch (NamingException e) {
            ds = null;

            LOGGER.error("Unable to acquire the connection pool to the database.", e);

            throw new ServletException("Unable to acquire the connection pool to the database", e);
        }
    }

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {
        LogContext.setIPAddress(req.getRemoteAddr());
        HttpSession session = req.getSession(false);
        if(session == null) {
            res.sendRedirect("/login");
            return;
        }
        LogContext.removeIPAddress();
        User user = (User) session.getAttribute("user");
        if(user == null) {
            res.sendRedirect("/login");
            throw new ServletException("User is not logged in");
        }
        try {
            if(doFilter(req,user)) {
                chain.doFilter(req, res);
            } else {
                ErrorCode.RESOURCE_NOT_FOUND.sendError(LOGGER, res);
            }
        } catch (SQLException e) {
            LOGGER.error("Unable to perform user check for resource access",e);
        }
    }

    protected Connection getConnection() throws SQLException {
        return ds.getConnection();
    }

    protected abstract boolean doFilter(HttpServletRequest req, User user) throws SQLException, IOException;
}
