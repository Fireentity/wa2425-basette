package it.unipd.dei.webapp.dao.tables;

import it.unipd.dei.webapp.dao.Table;
import it.unipd.dei.webapp.resource.entities.Board;
import org.intellij.lang.annotations.Language;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * The {@code BoardTable} class provides methods to perform CRUD operations
 * on the {@code klotski.boards} table in the database, as well as mapping
 * SQL results into {@link Board}.
 */
public class BoardTable implements Table {

    /**
     * SQL query to select a board based on the ID.
     */
    @Language("SQL")
    private static final String SELECT_BOARD_BY_ID =
            "SELECT boards.id, boards.width, boards.height, boards.exit_x, boards.exit_y " +
                    "FROM klotski.boards " +
                    "WHERE boards.id = ?;";

    /**
     * SQL query to insert a new board into the database.
     */
    @Language("SQL")
    private static final String INSERT_BOARD =
            "INSERT INTO klotski.boards (width, height, exit_x, exit_y) VALUES (?, ?, ?, ?);";

    /**
     * SQL query to update a board based on its ID.
     */
    @Language("SQL")
    private static final String UPDATE_BOARD_BY_MATCH_ID =
            "UPDATE klotski.boards " +
                    "SET width = ?, height = ?, exit_x = ?, exit_y = ? " +
                    "FROM klotski.matches " +
                    "WHERE boards.id = matches.board_id AND matches.id = ?;";

    /**
     * SQL query to delete a board based on its match ID.
     */
    @Language("SQL")
    private static final String DELETE_BOARD_BY_MATCH_ID =
            "DELETE FROM klotski.boards " +
                    "USING klotski.matches " +
                    "WHERE matches.board_id = boards.id " +
                    "AND matches.id = ?;";

    /**
     * Retrieves the board for the specified ID.
     *
     * @param boardId the match identifier.
     * @return a populated Board object or null if not found.
     * @throws SQLException if a database access error occurs.
     */
    public Board getBoardById(Connection con, int boardId) throws SQLException {
        try (ResultSet resultSet = query(con, SELECT_BOARD_BY_ID, boardId)) {
            return mapToSingle(resultSet, this::mapToObject);
        }
    }

    /**
     * Inserts a new board into the database.
     *
     * @param con    the database connection.
     * @param width  the width of the board.
     * @param height the height of the board.
     * @param exitX  the x-coordinate of the board's exit.
     * @param exitY  the y-coordinate of the board's exit.
     * @return the generated ID of the newly inserted board.
     * @throws SQLException if an error occurs during insertion.
     */
    public int insertBoard(Connection con, int width, int height, int exitX, int exitY) throws SQLException {
        try (ResultSet resultSet = updateReturnKeys(con, INSERT_BOARD, width, height, exitX, exitY)) {
            if (resultSet.next()) {
                return resultSet.getInt("id");
            }
            throw new SQLException("Unable to get generated board id");
        }
    }

    /**
     * Updates the board's properties.
     *
     * @param con    the database connection.
     * @param matchId the match's unique identifier.
     * @param width  the new width of the board.
     * @param height the new height of the board.
     * @param exitX  the new x-coordinate of the exit.
     * @param exitY  the new y-coordinate of the exit.
     * @throws SQLException if the update fails or affects no rows.
     */
    public void updateBoardByMatchId(Connection con, int matchId, int width, int height, int exitX, int exitY) throws SQLException {
        try (Statement statement = update(con, UPDATE_BOARD_BY_MATCH_ID,
                width,
                height,
                exitX,
                exitY,
                matchId)) {
            int rows = statement.getUpdateCount();
            if (rows == 0) {
                throw new SQLException("Board update failed for match id " + matchId);
            }
        }
    }

    /**
     * Deletes a board from the database by match ID.
     *
     * @param con     the database connection.
     * @param matchId the match ID whose board should be deleted.
     * @throws SQLException if the deletion fails or affects no rows.
     */
    public void deleteBoard(Connection con, int matchId) throws SQLException {
        try (Statement statement = update(con, DELETE_BOARD_BY_MATCH_ID, matchId)) {
            int rows = statement.getUpdateCount();
            if (rows == 0) {
                throw new SQLException("Board deletion failed for match id " + matchId);
            }
        }
    }

    /**
     * Maps a single {@link ResultSet} row into a {@link Board} using default table aliases.
     *
     * @param result the SQL result set.
     * @return a {@link Board} object.
     * @throws SQLException if data extraction fails.
     */
    public Board mapToObject(ResultSet result) throws SQLException {
        return new Board(
                result.getInt("id"),
                result.getInt("width"),
                result.getInt("height"),
                result.getInt("exit_x"),
                result.getInt("exit_y")
        );
    }
}
