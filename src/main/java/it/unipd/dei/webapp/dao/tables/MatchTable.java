package it.unipd.dei.webapp.dao.tables;

import it.unipd.dei.webapp.dao.Table;
import it.unipd.dei.webapp.resource.entities.Match;
import org.intellij.lang.annotations.Language;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

/**
 * The {@code MatchTable} class provides methods for interacting with the {@code klotski.matches} table
 * in the database. It supports inserting new matches, retrieving match data, verifying access rights,
 * and marking matches as finished.
 */
public class MatchTable implements Table {

    /**
     * SQL statement for inserting a new match and returning its generated ID.
     */    @Language("SQL")
    private static final String INSERT_MATCH =
            "INSERT INTO klotski.matches (finished, board_id, initial_board_id, user_id) VALUES (?, ?, ?, ?) RETURNING id;";

    /**
     * SQL statement for retrieving match data along with board and tile information.
     */    @Language("SQL")
    private static final String SELECT_MATCH =
            "SELECT matches.id, matches.created_at, matches.finished, matches.start_configuration_id, matches.user_id " +
                    "FROM klotski.matches matches " +
                    "JOIN klotski.moves ON matches.id = moves.match_id " +
                    "JOIN klotski.boards ON matches.id = boards.match_id " +
                    "JOIN klotski.board_tiles on boards.match_id = board_tiles.board_match_id " +
                    "WHERE matches.id = ?;";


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
     * @param con              the database connection.
     * @param finished         whether the match is finished.
     * @param boardId          the current board ID.
     * @param initialBoardId   the ID of the initial board configuration.
     * @param userId           the user who owns the match.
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
     * Retrieves a match by its ID, including its associated boards.
     *
     * @param con     the database connection.
     * @param matchId the match ID to look up.
     * @return an {@link Optional} containing the {@link Match} if found; empty otherwise.
     * @throws SQLException if an error occurs during retrieval.
     */
    public Optional<Match> getMatchById(Connection con, int matchId) throws SQLException {
        try (ResultSet resultSet = query(con, SELECT_MATCH, matchId)) {
            return Optional.ofNullable(mapToSingle(resultSet, this::mapToObject));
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
     * Maps a {@link ResultSet} to a {@link Match} using the default alias.
     *
     * @param resultSet the result set returned by the query.
     * @return the corresponding {@link Match} object.
     * @throws SQLException if a mapping error occurs.
     */
    private Match mapToObject(ResultSet resultSet) throws SQLException {
        return mapToObject(resultSet, "matches");
    }

    /**
     * Maps a {@link ResultSet} to a {@link Match} using a custom table alias.
     *
     * @param resultSet  the result set containing the match data.
     * @param matchTable the alias used for the match table.
     * @return a populated {@link Match} object.
     * @throws SQLException if a mapping error occurs.
     */
    public Match mapToObject(ResultSet resultSet, String matchTable) throws SQLException {
        return new Match(resultSet.getInt(matchTable + ".id"),
                resultSet.getLong(matchTable + ".created_at"),
                resultSet.getBoolean(matchTable + ".finished"),
                resultSet.getInt(matchTable + ".user_id")
        );
    }
}
