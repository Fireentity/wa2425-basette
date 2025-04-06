package it.unipd.dei.webapp.dao.tables;

import it.unipd.dei.webapp.dao.Table;
import it.unipd.dei.webapp.resource.entities.User;
import org.intellij.lang.annotations.Language;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserTable implements Table {

    // SQL statement for inserting a new user.
    // The password is hashed using PostgreSQL's md5 function.
    @Language("SQL")
    private static final String INSERT_USER =
            "INSERT INTO klotski.users (email, password) VALUES (?, md5(?)) RETURNING id;";

    // SQL statement for authenticating a user.
    @Language("SQL")
    private static final String LOGIN_USER =
            "SELECT id as user_id, email as user_email, password as user_password FROM klotski.users WHERE email = ? AND password = md5(?);";

    /**
     * Inserts a new user into the users table and returns the generated user id.
     *
     * @param email    the user's email.
     * @param password the user's plaintext password.
     * @return the generated user id.
     * @throws SQLException if an error occurs during insertion.
     */
    public int insertUser(Connection con, String email, String password) throws SQLException {
        try (ResultSet resultSet = updateReturnKeys(con, INSERT_USER, email, password)) {
            if (resultSet.next()) {
                return resultSet.getInt("id");
            } else {
                throw new SQLException("User insertion failed, no ID returned.");
            }
        }
    }

    /**
     * Authenticates a user using their email and plaintext password.
     *
     * @param email    the user's email.
     * @param password the user's plaintext password.
     * @return a User object if authentication is successful, or null if no match is found.
     * @throws SQLException if an error occurs during the query.
     */
    public User loginUser(Connection con, String email, String password) throws SQLException {
        try (ResultSet resultSet = query(con, LOGIN_USER, email, password)) {
            return mapToSingle(resultSet, this::mapToObject);
        }
    }

    public User mapToObject(ResultSet result) throws SQLException {
        return new User(result.getInt("user_id"),
                result.getString("user_email"),
                result.getString("user_password"));
    }
}
