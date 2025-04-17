package it.unipd.dei.webapp.dao.tables;

import it.unipd.dei.webapp.dao.Table;
import it.unipd.dei.webapp.resource.entities.Match;
import org.intellij.lang.annotations.Language;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/**
 * The {@code MatchTable} class provides methods for interacting with the {@code klotski.matches} table
 * in the database. It supports inserting new matches, retrieving match data, verifying access rights,
 * and marking matches as finished.
 */
public class MatchTable implements Table {

    /**
     * SQL statement for inserting a new match and returning its generated ID.
     */
    @Language("SQL")
    private static final String INSERT_MATCH =
            "INSERT INTO klotski.matches (finished, board_id, initial_board_id, user_id) VALUES (?, ?, ?, ?) RETURNING id;";

    /**
     * SQL statement for retrieving match data along with board and tile information.
     */
    @Language("SQL")
    private static final String SELECT_MATCH =
            "SELECT matches.id, " +
                    "matches.created_at, " +
                    "matches.finished, " +
                    "matches.initial_board_id, " +
                    "matches.board_id, " +
                    "matches.user_id " +
                    "FROM klotski.matches matches " +
                    "WHERE matches.id = ?;";

    /**
     * SQL statement for retrieving match data along with board and tile information.
     */
    @Language("SQL")
    private static final String SELECT_PAGINATED_MATCHES = """
            SELECT
            m.id,
            m.finished,
            m.user_id,
            m.board_id,
            m.initial_board_id,
            m.created_at
            FROM klotski.matches AS m
            WHERE m.user_id = ?
            ORDER BY m.created_at DESC
            LIMIT ?
            OFFSET (? * ?);""";


    @Language("SQL")
    private static final String SELECT_UNFINISHED_MATCH = """
            SELECT *
            FROM klotski.matches
            WHERE user_id = ?
              AND finished = false
            ORDER BY created_at DESC
            LIMIT 1;
            """;


    /**
     * SQL query to check if a user can access a specific match.
     */
    @Language("SQL")
    private static final String CAN_ACCESS_MATCH = "SELECT EXISTS (SELECT 1 FROM klotski.matches WHERE user_id = ? AND id = ?);";

    /**
     * SQL query to mark a match as finished.
     */
    @Language("SQL")
    private static final String END_MATCH = "UPDATE klotski.matches SET finished = true WHERE id = ?;";

    public List<Match> getMatches(Connection connection, int userId, int pageNumber, int pageSize) throws SQLException {
        // Calculate offset: (pageNumber - 1) * pageSize
        int offset = (pageNumber - 1) * pageSize;

        try (ResultSet resultSet = query(connection, SELECT_PAGINATED_MATCHES, userId, pageSize, offset, pageSize)) {
            return mapToList(resultSet, this::mapToObject);
        }
    }

    /**
     * Checks if the specified user has access to the specified match.
     *
     * @param con     the database connection.
     * @param matchId the match identifier.
     * @param userId  the user identifier.
     * @return {@code true} if the user can access the match; {@code false} otherwise.
     * @throws SQLException if a database error occurs.
     */
    public boolean canAccessMatch(Connection con, int matchId, int userId) throws SQLException {
        try (ResultSet resultSet = query(con, CAN_ACCESS_MATCH, userId, matchId)) {
            if (resultSet.next()) {
                return resultSet.getBoolean(1);
            } else {
                return false;
            }
        }
    }

    /**
     * Inserts a new match into the database.
     *
     * @param con            the database connection.
     * @param finished       whether the match is finished.
     * @param boardId        the current board ID.
     * @param initialBoardId the ID of the initial board configuration.
     * @param userId         the user who owns the match.
     * @return the generated ID for the new match.
     * @throws SQLException if an error occurs during insertion.
     */
    public int insertMatch(Connection con, boolean finished, int boardId, int initialBoardId, int userId) throws SQLException {
        try (ResultSet resultSet = updateReturnKeys(con, INSERT_MATCH, finished, boardId, initialBoardId, userId)) {
            if (resultSet.next()) {
                return resultSet.getInt("id");
            } else {
                throw new SQLException("Match insertion failed, no ID returned.");
            }
        }
    }

    /**
     * Retrieves a match by its ID.
     *
     * @param con     the database connection.
     * @param matchId the match ID to look up.
     * @return an {@link Match} if found; null otherwise.
     * @throws SQLException if an error occurs during retrieval.
     */
    public Match getMatchById(Connection con, int matchId) throws SQLException {
        try (ResultSet resultSet = query(con, SELECT_MATCH, matchId)) {
            return mapToSingle(resultSet, this::mapToObject);
        }
    }

    /**
     * Retrieves the last unfinished match by the user ID.
     *
     * @param con    the database connection.
     * @param userId the user ID to look up.
     * @return an {@link Optional} containing the {@link Match} if found; empty otherwise.
     * @throws SQLException if an error occurs during retrieval.
     */
    public Match getLastUnfinishedMatchByUserId(Connection con, int userId) throws SQLException {
        try (ResultSet resultSet = query(con, SELECT_UNFINISHED_MATCH, userId)) {
            return mapToSingle(resultSet, this::mapToObject);
        }
    }


    /**
     * Marks a match as finished by updating its status in the database.
     *
     * @param con     the database connection.
     * @param matchId the match ID to mark as finished.
     * @throws SQLException if the update fails or no row is affected.
     */
    public void finishMatch(Connection con, int matchId) throws SQLException {
        try (Statement statement = update(con, END_MATCH, matchId)) {
            int rows = statement.getUpdateCount();
            if (rows == 0) {
                throw new SQLException("Finishing match failed for match id " + matchId);
            }
        }
    }

    /**
     * Maps a {@link ResultSet} to a {@link Match}.
     *
     * @param resultSet the result set containing the match data.
     * @return a populated {@link Match} object.
     * @throws SQLException if a mapping error occurs.
     */
    public Match mapToObject(ResultSet resultSet) throws SQLException {
        return new Match(
                resultSet.getInt("id"),
                resultSet.getTimestamp("created_at").getTime(),
                resultSet.getBoolean("finished"),
                resultSet.getInt("user_id"),
                resultSet.getInt("initial_board_id"),
                resultSet.getInt("board_id")
        );
    }
}
