package it.unipd.dei.webapp.dao.tables;

import it.unipd.dei.webapp.dao.Table;
import it.unipd.dei.webapp.resource.entities.User;
import org.intellij.lang.annotations.Language;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Provides data access methods for the {@code klotski.users} table in the database.
 * <p>
 * This class supports user insertion and authentication by interacting with the database
 * through SQL queries. Passwords are securely hashed using PostgreSQL's {@code md5()} function.
 * </p>
 */
public class UserTable implements Table {

    /**
     * SQL statement used to insert a new user into the database.
     * <p>
     * The password is hashed using PostgreSQL's {@code md5} function for security.
     * </p>
     */
    @Language("SQL")
    private static final String INSERT_USER =
            "INSERT INTO klotski.users (email, password) VALUES (?, md5(?)) RETURNING id;";

    /**
     * SQL statement used to authenticate a user by matching their email and hashed password.
     */
    @Language("SQL")
    private static final String LOGIN_USER =
            "SELECT id as user_id, email as user_email, password as user_password FROM klotski.users WHERE email = ? AND password = md5(?);";

    @Language("SQL")
    private static final String USER_EXISTS_BY_EMAIL = """
            SELECT 1 FROM klotski.users WHERE email = ?
            """;

    @Language("SQL")
    private static final String USER_EXISTS_BY_ID = """
            SELECT 1 FROM klotski.users WHERE id = ?
            """;

    /**
     * Inserts a new user into the {@code klotski.users} table.
     *
     * @param con      the connection to the database.
     * @param email    the email address of the user.
     * @param password the plaintext password of the user.
     * @return the auto-generated ID of the newly inserted user.
     * @throws SQLException if a database access error occurs or no ID is returned.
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
     * Authenticates a user using the provided credentials.
     * <p>
     * It checks whether a user with the given email and password exists
     * in the database. The password is compared using its MD5 hash.
     * </p>
     *
     * @param con      the connection to the database.
     * @param email    the user's email address.
     * @param password the user's plaintext password.
     * @return a {@link User} object if authentication is successful; {@code null} otherwise.
     * @throws SQLException if a database access error occurs.
     */
    public User loginUser(Connection con, String email, String password) throws SQLException {
        try (ResultSet resultSet = query(con, LOGIN_USER, email, password)) {
            return mapToSingle(resultSet, this::mapToObject);
        }
    }

    public boolean userExists(Connection con, String email) throws SQLException {
        try (ResultSet resultSet = query(con, USER_EXISTS_BY_EMAIL, email)) {
            if(!resultSet.next()) {
                return false;
            }

            return resultSet.getBoolean(1);
        }
    }

    public boolean userExists(Connection con, int userId) throws SQLException {
        try (ResultSet resultSet = query(con, USER_EXISTS_BY_ID, userId)) {
            if(!resultSet.next()) {
                return false;
            }

            return resultSet.getBoolean(1);
        }
    }

    /**
     * Maps the current row of a {@link ResultSet} to a {@link User} object.
     *
     * @param result the {@link ResultSet} containing user data.
     * @return a {@link User} object populated from the current row of the result set.
     * @throws SQLException if a database access error occurs.
     */
    public User mapToObject(ResultSet result) throws SQLException {
        return new User(result.getInt("user_id"),
                result.getString("user_email"),
                result.getString("user_password"));
    }
}
