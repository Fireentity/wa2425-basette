package it.unipd.dei.webapp.dao.tables;

import it.unipd.dei.webapp.dao.Table;
import it.unipd.dei.webapp.resource.entities.Move;
import org.intellij.lang.annotations.Language;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

public class MoveTable implements Table {

    @Language("SQL")
    private static final String INSERT_MOVE =
            "INSERT INTO klotski.moves (direction, tile_id, match_id) VALUES (?, ?, ?);";

    @Language("SQL")
    private static final String DELETE_MOVE =
                    "WITH last_move AS " +
                        "(SELECT id FROM klotski.moves WHERE match_id = ? ORDER BY id DESC LIMIT 1) " +
                    "DELETE FROM klotski.moves WHERE id IN (SELECT id FROM last_move);";

    @Language("SQL")
    private static final String GET_MOVES_BY_MATCH =
            "SELECT id as move_id, direction as move_direction, tile_id as move_tile_id, match_id as move_match_id " +
                    "FROM klotski.moves WHERE match_id = ? ORDER BY id;";

    @Language("SQL")
    private static final String GET_LAST_MOVE_BY_MATCH =
            "SELECT id as move_id, direction as move_direction, tile_id as move_tile_id, match_id as move_match_id " +
                    "FROM klotski.moves WHERE match_id = ? ORDER BY id DESC LIMIT 1;";

    @Language("SQL")
    private static final String DELETE_MOVES_BY_MATCH =
            "DELETE FROM klotski.moves WHERE match_id = ?;";

    public void insertMove(Connection con, Move move) throws SQLException {
        try (Statement statement = update(con, INSERT_MOVE, move.getDirection(), move.getTileId(), move.getMatchId())) {
            int rows = statement.getUpdateCount();
            if (rows == 0) {
                throw new SQLException("Move insertion failed.");
            }
        }
    }

    public List<Move> getMovesByMatchId(Connection con, int matchId) throws SQLException {
        try (ResultSet resultSet = query(con, GET_MOVES_BY_MATCH, matchId)) {
            return mapToList(resultSet, this::mapToObject);
        }
    }

    public Optional<Move> getLastMoveByMatchId(Connection con, int matchId) throws SQLException {
        try (ResultSet resultSet = query(con, GET_LAST_MOVE_BY_MATCH, matchId)) {
            return Optional.ofNullable(mapToSingle(resultSet, this::mapToObject));
        }
    }

    /**
     * Deletes the last move for a given match id.
     * <p>
     * This method uses a common table expression (CTE) to delete the move record corresponding to the last move.
     * </p>
     *
     * @param matchId the match id.
     * @throws SQLException if no move is deleted or if a database error occurs.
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
     * Deletes all moves associated with a given match.
     *
     * @param matchId the match id.
     * @throws SQLException if a database error occurs.
     */
    public void deleteAllMovesByMatchId(Connection con, int matchId) throws SQLException {
        try (Statement ignore = update(con, DELETE_MOVES_BY_MATCH, matchId)) {
            //Do nothing
        }
    }

    public Move mapToObject(ResultSet resultSet) throws SQLException {
        return new Move(
                resultSet.getShort("move_direction"),
                resultSet.getInt("move_tile_id"),
                resultSet.getInt("move_match_id")
        );
    }
}
