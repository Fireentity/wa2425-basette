package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.UserTable;
import it.unipd.dei.webapp.resource.entities.User;

import java.sql.Connection;
import java.sql.SQLException;

public final class UserLoginDAO extends AbstractDAO<User> {

    private final UserTable userTable;
    private final String email;
    private final String password;

    /**
     * Creates a new UserLoginDAO.
     *
     * @param con the database connection.
     * @param email the user's email.
     * @param password the user's plaintext password.
     */
    public UserLoginDAO(final Connection con, UserTable userTable, String email, String password) {
        super(con);
        this.userTable = userTable;
        this.email = email;
        this.password = password;
    }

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
