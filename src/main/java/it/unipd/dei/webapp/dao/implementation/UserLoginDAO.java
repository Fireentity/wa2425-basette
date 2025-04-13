package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.UserTable;
import it.unipd.dei.webapp.resource.entities.User;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * DAO for handling user login.
 * <p>
 * This class is responsible for authenticating a user by verifying the provided email and password
 * against the records in the database.
 * </p>
 *
 * <p>
 * On success, it returns a {@link User} object populated with user information.
 * On failure, it returns {@code null}.
 * </p>
 *
 * <p>
 * This class encapsulates the authentication logic and delegates database interaction to {@link UserTable}.
 * </p>
 */
public final class UserLoginDAO extends AbstractDAO<User> {

    /**
     * Reference to the {@link UserTable} used for querying user credentials.
     */
    private final UserTable userTable;

    /**
     * The email address provided for login.
     */
    private final String email;

    /**
     * The plaintext password provided for login.
     */
    private final String password;

    /**
     * Creates a new {@code UserLoginDAO}.
     *
     * @param con       the active database connection.
     * @param email     the user's email address.
     * @param password  the user's plaintext password.
     */
    public UserLoginDAO(final Connection con, String email, String password) {
        super(con);
        this.userTable = new UserTable();
        this.email = email;
        this.password = password;
    }

    /**
     * Executes the login logic by verifying the provided email and password.
     * <p>
     * Delegates to {@link UserTable#loginUser(Connection, String, String)} and sets the result
     * in {@code outputParam}. Logs errors if database interaction fails.
     * </p>
     *
     * @throws SQLException if a database error occurs during the login attempt.
     */
    @Override
    protected void doAccess() throws Exception {
        try {
            outputParam = userTable.loginUser(con, email, password);
        } catch (SQLException e) {
            LOGGER.error("Error logging in user with email {}.", email, e);
            throw e;
        }
    }
}
