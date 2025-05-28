package it.unipd.dei.webapp.dao.tables;

import it.unipd.dei.webapp.dao.Table;
import it.unipd.dei.webapp.game.Direction;
import it.unipd.dei.webapp.resource.entities.Move;
import org.intellij.lang.annotations.Language;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/**
 * Handles database operations related to tile movements in the Klotski game.
 * <p>
 * This class manages the insertion, retrieval, and deletion of moves
 * associated with specific matches in the {@code klotski.moves} table.
 * </p>
 */
public class MoveTable implements Table {

    /**
     * SQL query to insert a new move into the {@code klotski.moves} table.
     */
    @Language("SQL")
    private static final String INSERT_MOVE =
            "INSERT INTO klotski.moves (direction, tile_id, match_id) VALUES (?, ?, ?);";

    /**
     * SQL query to delete the last move for a given match using a CTE.
     */
    @Language("SQL")
    private static final String DELETE_MOVE =
            "WITH last_move AS " +
                    "(SELECT id FROM klotski.moves WHERE match_id = ? ORDER BY id DESC LIMIT 1) " +
                    "DELETE FROM klotski.moves WHERE id IN (SELECT id FROM last_move);";

    /**
     * SQL query to retrieve all moves associated with a specific match.
     */
    @Language("SQL")
    private static final String GET_MOVES_BY_MATCH =
            "SELECT id, direction, tile_id, match_id " +
                    "FROM klotski.moves WHERE match_id = ? ORDER BY id;";

    /**
     * SQL query to retrieve the most recent move for a given match.
     */
    @Language("SQL")
    private static final String GET_LAST_MOVE_BY_MATCH =
            "SELECT id, direction, tile_id, match_id " +
                    "FROM klotski.moves WHERE match_id = ? ORDER BY id DESC LIMIT 1;";

    /**
     * SQL query to delete all moves associated with a specific match.
     */
    @Language("SQL")
    private static final String DELETE_MOVES_BY_MATCH = "DELETE FROM klotski.moves WHERE match_id = ?;";

    /**
     * Inserts a new move into the database.
     *
     * @param con  the database connection.
     * @param tileId the move to insert.
     * @param matchId the match.
     * @param direction direction of the move.
     * @throws SQLException if the insertion fails or a database error occurs.
     */
    public void insertMove(Connection con, int tileId, int matchId, Direction direction) throws SQLException {
        try (Statement statement = update(con, INSERT_MOVE, direction.ordinal(), tileId, matchId)) {
            int rows = statement.getUpdateCount();
            if (rows == 0) {
                throw new SQLException("Move insertion failed.");
            }
        }
    }

    /**
     * Retrieves all moves associated with a specific match ID.
     *
     * @param con     the database connection.
     * @param matchId the match ID whose moves should be fetched.
     * @return a list of {@link Move} objects ordered by insertion.
     * @throws SQLException if a database access error occurs.
     */
    public List<Move> getMovesByMatchId(Connection con, int matchId) throws SQLException {
        try (ResultSet resultSet = query(con, GET_MOVES_BY_MATCH, matchId)) {
            return mapToList(resultSet, this::mapToObject);
        }
    }

    /**
     * Retrieves the most recent move for a given match ID.
     *
     * @param con     the database connection.
     * @param matchId the match ID to query.
     * @return an {@link Optional} containing the last {@link Move}, or empty if none is found.
     * @throws SQLException if a database access error occurs.
     */
    public Optional<Move> getLastMoveByMatchId(Connection con, int matchId) throws SQLException {
        try (ResultSet resultSet = query(con, GET_LAST_MOVE_BY_MATCH, matchId)) {
            return Optional.ofNullable(mapToSingle(resultSet, this::mapToObject));
        }
    }

    /**
     * Deletes the most recent move for the specified match.
     *
     * @param con     the database connection.
     * @param matchId the match ID whose last move should be deleted.
     * @throws SQLException if no move is deleted or a database error occurs.
     */
    public void deleteLastMovement(Connection con, int matchId) throws SQLException {
        try (Statement statement = update(con, DELETE_MOVE, matchId)) {
            int rows = statement.getUpdateCount();
            if (rows == 0) {
                throw new SQLException("No last move deleted for match id " + matchId);
            }
        }
    }

    /**
     * Deletes all moves associated with the specified match ID.
     *
     * @param con     the database connection.
     * @param matchId the match ID whose moves should be deleted.
     * @throws SQLException if a database error occurs.
     */
    public void deleteAllMovesByMatchId(Connection con, int matchId) throws SQLException {
        try (Statement ignore = update(con, DELETE_MOVES_BY_MATCH, matchId)) {
            // Deletion is attempted silently.
        }
    }

    /**
     * Maps a {@link ResultSet} row to a {@link Move} object.
     *
     * @param resultSet the result set pointing to a row of move data.
     * @return a {@link Move} instance.
     * @throws SQLException if a database access error occurs.
     */
    public Move mapToObject(ResultSet resultSet) throws SQLException {
        return new Move(
                Direction.fromCode(resultSet.getShort("direction")),
                resultSet.getInt("tile_id"),
                resultSet.getInt("match_id"),
                resultSet.getInt("id")
        );
    }
}
