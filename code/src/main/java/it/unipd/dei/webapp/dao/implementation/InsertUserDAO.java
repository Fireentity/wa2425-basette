package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.UserTable;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * DAO (Data Access Object) for inserting a new user into the system.
 * <p>
 * This class handles the creation of a new user record in the database, using the provided
 * email and plaintext password. The underlying SQL logic is handled by the {@link UserTable}.
 * </p>
 *
 * <p>
 * Upon successful insertion, it sets the generated user ID as the output parameter.
 * </p>
 */
public final class InsertUserDAO extends AbstractDAO<Integer> {

    /**
     * The DAO helper for interacting with the user table.
     */
    private final UserTable userTable;

    /**
     * The user's plaintext password.
     */
    private final String password;

    /**
     * The user's email address.
     */
    private final String email;

    /**
     * Constructs a new {@code InsertUserDAO} to insert a user.
     *
     * @param con      the database connection to use.
     * @param password the user's password (in plaintext).
     * @param email    the user's email.
     */
    public InsertUserDAO(final Connection con, String password, String email) {
        super(con);
        this.password = password;
        this.email = email;
        this.userTable = new UserTable();
    }

    /**
     * Inserts a new user into the database.
     * <p>
     * This method delegates to {@link UserTable#insertUser(Connection, String, String)}
     * and stores the resulting user ID in {@code outputParam}.
     * </p>
     *
     * @throws SQLException if a database error occurs during insertion.
     */
    @Override
    protected void doAccess() throws Exception {
        try {
            if(userTable.userExists(con, email)) {
                return;
            }

            int id = userTable.insertUser(con, email, password);
            LOGGER.info("User inserted with id {}.", id);
            outputParam = id;
        } catch (SQLException e) {
            LOGGER.error("Error inserting user with email {}.", email, e);
            throw e;
        }
    }
}
