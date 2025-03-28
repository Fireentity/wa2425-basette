package it.unipd.dei.webapp.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * DAO implementation to insert a new User record into the database.
 */
public final class InsertUserDAO extends AbstractDAO<Void> {

    // SQL statement to insert a new user.
    private static final String STATEMENT =
            "INSERT INTO klotski.users (email, password) VALUES (?, md5(?));";

    private final String email;
    private final String password;

    /**
     * Creates a new InsertUserDAO.
     *
     * @param con  the connection to the database.
     * @param user the User record containing the data to be inserted.
     */
    public InsertUserDAO(final Connection con, final String email, final String password) {
        super(con);
        this.email = email;
        this.password = password;
    }

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement ps = null;
        try {
            // Prepare the statement using the defined SQL string.
            ps = con.prepareStatement(STATEMENT);
            // Bind the parameters from the User record.
            // Bind the email.
            ps.setString(1, email);

            ps.setString(2, password);

            // Execute the update (INSERT) query.
            ps.executeUpdate();
        } finally {
            // Ensure that the PreparedStatement is closed to free up resources.
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    LOGGER.error("Error closing PreparedStatement", e);
                }
            }
        }
    }
}
