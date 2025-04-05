package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resource.entities.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO implementation for authenticating a user.
 * 
 * This DAO verifies a user by matching the provided email and plain-text password 
 * (hashed via PostgreSQL's md5 function) against the stored values.
 */
public final class UserLoginDAO extends AbstractDAO<User> {

    // SQL statement to retrieve a user by email and password (hashed using md5)
    private static final String STATEMENT =
            "SELECT id, email, password " +
            "FROM klotski.users " +
            "WHERE email = ? AND password = md5(?);";

    private final User user;

    /**
     * Creates a new UserAuthenticationDAO.
     *
     * @param con      the connection to the database.
     * @param email    the email address provided by the user.
     * @param password the plain-text password provided by the user.
     */
    public UserLoginDAO(final Connection con, User user) {
        super(con);
        this.user = user;
    }

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            // Prepare the statement using the defined SQL query.
            ps = con.prepareStatement(STATEMENT);
            // Bind the email and password parameters.
            ps.setString(1, user.email());
            ps.setString(2, user.password());

            // Execute the query.
            rs = ps.executeQuery();

            // Process the result set.
            if (rs.next()) {
                // Retrieve the user fields.
                int id = rs.getInt("id");
                String userEmail = rs.getString("email");
                String userPassword = rs.getString("password");

                // Create the User record and set it as the output parameter.
                outputParam = new User(id, userEmail, userPassword);
            }
        } finally {
            // Close the ResultSet and PreparedStatement to avoid resource leaks.
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    LOGGER.error("Error closing ResultSet", e);
                }
            }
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
