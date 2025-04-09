package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.UserTable;

import java.sql.Connection;
import java.sql.SQLException;

public final class InsertUserDAO extends AbstractDAO<Integer> {

    private final UserTable userTable;
    private final String password;
    private final String email;

    /**
     * Creates a new InsertUserDAO.
     *
     * @param con the database connection.
     * @param email the email of the user.
     * @param password the password of the user in plaintext.
     */
    public InsertUserDAO(final Connection con, String password, String email) {
        super(con);
        this.password = password;
        this.email = email;
        this.userTable = new UserTable();
    }

    @Override
    protected void doAccess() throws Exception {
        try {
            int id = userTable.insertUser(con, email, password);
            LOGGER.info("User inserted with id {}.", id);
            outputParam = id;
        } catch (SQLException e) {
            LOGGER.error("Error inserting user with email {}.", email, e);
            throw e;
        }
    }
}
