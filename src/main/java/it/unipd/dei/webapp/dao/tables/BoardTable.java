package it.unipd.dei.webapp.dao.tables;

import it.unipd.dei.webapp.dao.Table;
import it.unipd.dei.webapp.resource.entities.Board;
import org.intellij.lang.annotations.Language;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

/**
 * The {@code BoardTable} class provides methods to perform CRUD operations
 * on the {@code klotski.boards} table in the database, as well as mapping
 * SQL results into {@link Board} objects including their associated tiles.
 */
public class BoardTable implements Table {

    /**
     * SQL query to select a board and its tiles based on a match ID.
     */
    @Language("SQL")
    private static final String SELECT_CURRENT_BOARD =
            "SELECT boards.id as board_id, boards.width as board_width, boards.height as board_height, boards.exit_x as board_exit_x, boards.exit_y as board_exit_y, " +
                    "board_tiles.id as tile_id, board_tiles.x as tile_x, board_tiles.y as tile_y, board_tiles.width as tile_width, " +
                    "board_tiles.height as tile_height, board_tiles.winning as tile_winning, board_tiles.board_id as board_id " +
                    "FROM klotski.boards " +
                    "JOIN klotski.board_tiles ON boards.id = board_tiles.board_id " +
                    "JOIN klotski.matches ON boards.id = matches.board_id " +
                    "WHERE matches.id = ?;";

    /**
     * SQL query to select a board and its tiles based on a match ID.
     */
    @Language("SQL")
    private static final String SELECT_INITIAL_BOARD =
            "SELECT boards.id as board_id, boards.width as board_width, boards.height as board_height, boards.exit_x as board_exit_x, boards.exit_y as board_exit_y, " +
                    "tile.id as tile_id, tile.x as tile_x, tile.y as tile_y, tile.width as tile_width, " +
                    "tile.height as tile_height, tile.winning as tile_winning, tile.board_id as board_id " +
                    "FROM klotski.boards " +
                    "JOIN klotski.board_tiles as tile ON boards.id = tile.board_id " +
                    "JOIN klotski.matches ON boards.id = matches.initial_board_id " +
                    "WHERE matches.id = ?;";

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
    private static final String DELETE_BOARD =
            "DELETE FROM klotski.boards WHERE match_id = ?;";


    /**
     * The {@link TileTable} instance used to retrieve and map tile data.
     */
    private final TileTable tileTable;

    /**
     * Constructs a {@code BoardTable} with the given {@link TileTable} dependency.
     *
     * @param tileTable the tile table used for tile-related operations.
     */
    public BoardTable(TileTable tileTable) {
        this.tileTable = tileTable;
    }

    /**
     * Retrieves the board (along with its associated tiles) for the specified match ID.
     *
     * @param matchId the board (match) identifier.
     * @return a populated Board object or null if not found.
     * @throws SQLException if a database access error occurs.
     */
    public Optional<Board> getBoardByMatchId(Connection con, int matchId) throws SQLException {
        try (ResultSet resultSet = query(con, SELECT_CURRENT_BOARD, matchId)) {
            return Optional.ofNullable(mapToSingle(resultSet, this::mapToObject));
        }
    }

    /**
     * Retrieves the board (along with its associated tiles) for the specified match ID.
     *
     * @param matchId the board (match) identifier.
     * @return a populated Board object or null if not found.
     * @throws SQLException if a database access error occurs.
     */
    public Optional<Board> getInitialBoardByMatchId(Connection con, int matchId) throws SQLException {
        try (ResultSet resultSet = query(con, SELECT_INITIAL_BOARD, matchId)) {
            return Optional.ofNullable(mapToSingle(resultSet, this::mapToObject));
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
        try (Statement statement = update(con, DELETE_BOARD, matchId)) {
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
                result.getInt("board_id"),
                result.getInt("board_width"),
                result.getInt("board_height"),
                result.getInt("board_exit_x"),
                result.getInt("board_exit_y"),
                mapToList(result, tileTable::mapToObject));
    }
}
