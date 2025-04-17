package it.unipd.dei.webapp.dao.tables;

import it.unipd.dei.webapp.dao.Table;
import it.unipd.dei.webapp.game.Direction;
import it.unipd.dei.webapp.resource.config.TileConfig;
import it.unipd.dei.webapp.resource.entities.Tile;
import org.intellij.lang.annotations.Language;

import java.sql.*;
import java.util.List;
import java.util.Optional;

/**
 * Manages database operations for the {@code klotski.board_tiles} table.
 * <p>
 * This class provides methods to insert tiles into a board and to move
 * tiles by updating their positions according to the given direction.
 * </p>
 */
public class TileTable implements Table {
    @Language("SQL")
    private static final String SELECT_TILE =
            "SELECT id, width, height, x, y, winning, board_id " +
                    "FROM klotski.tiles WHERE id = ? AND board_id = ?;";


    @Language("SQL")
    private static final String SELECT_TILES_BY_BOARD_ID = """
            SELECT
                tiles.id,
                tiles.board_id,
                tiles.x,
                tiles.y,
                tiles.width,
                tiles.height,
                tiles.winning
            FROM
                klotski.tiles
            JOIN
                klotski.boards ON boards.id = tiles.board_id
            WHERE
                boards.id = ?;
            
            """;

    @Language("SQL")
    private static final String SELECT_INITIAL_BOARD_TILES_BY_MATCH_ID = """
            SELECT
                tiles.id,
                tiles.board_id,
                tiles.x,
                tiles.y,
                tiles.width,
                tiles.height,
                tiles.winning
            FROM
                klotski.tiles
            JOIN
                klotski.matches ON matches.initial_board_id = tiles.board_id
            WHERE
                matches.id = ?;
            
            """;

    /**
     * SQL statement used to insert a new tile into the database.
     */
    @Language("SQL")
    private static final String INSERT_TILE =
            "INSERT INTO klotski.tiles (board_id, x, y, width, height, winning) VALUES (?, ?, ?, ?, ?, ?);";

    /**
     * SQL statement used to move an existing tile by updating its coordinates.
     */
    @Language("SQL")
    private static final String MOVE_TILE =
            "UPDATE klotski.tiles SET x = x + ?, y = y + ? WHERE id = ?;";

    @Language("SQL")
    private static final String DELETE_TILES_BY_BOARD_ID =
            "DELETE FROM klotski.tiles WHERE board_id = ?;";

    /**
     * Inserts a list of tiles into the board specified by its ID.
     * <p>
     * Each tile's position, dimensions, and winning status are inserted as part of the batch operation.
     * If any insertion fails, an exception is thrown.
     * </p>
     *
     * @param con     the database connection.
     * @param boardId the ID of the board to which tiles will be added.
     * @param tiles   a list of {@link TileConfig} representing the tiles to insert.
     * @throws SQLException if a database access error occurs or any insertion fails.
     */
    public void insertTiles(Connection con, int boardId, List<TileConfig> tiles) throws SQLException {
        try (PreparedStatement preparedStatement = con.prepareStatement(INSERT_TILE)) {
            for (TileConfig tile : tiles) {
                preparedStatement.setInt(1, boardId);
                preparedStatement.setInt(2, tile.getX());
                preparedStatement.setInt(3, tile.getY());
                preparedStatement.setInt(4, tile.getWidth());
                preparedStatement.setInt(5, tile.getHeight());
                preparedStatement.setBoolean(6, tile.isWinning());
                preparedStatement.addBatch();
            }

            int[] results = preparedStatement.executeBatch();
            for (int count : results) {
                if (count == 0) {
                    throw new SQLException("Tile insertion failed for board id " + boardId);
                }
            }
        }
    }

    public Optional<Tile> getTileById(Connection con, int tileId, int boardId) throws SQLException {
        try (ResultSet resultSet = query(con, SELECT_TILE, tileId, boardId)) {
            return Optional.ofNullable(mapToSingle(resultSet, this::mapToObject));
        }
    }

    public List<Tile> getTilesByBoardId(Connection con, int boardId) throws SQLException {
        try (ResultSet resultSet = query(con, SELECT_TILES_BY_BOARD_ID, boardId)) {
            return mapToList(resultSet, this::mapToObject);
        }
    }


    public List<Tile> getInitialBoardTilesByMatchId(Connection con, int matchId) throws SQLException {
        try (ResultSet resultSet = query(con, SELECT_INITIAL_BOARD_TILES_BY_MATCH_ID, matchId)) {
            return mapToList(resultSet, this::mapToObject);
        }
    }

    /**
     * Moves a tile by updating its position based on the specified direction.
     * <p>
     * The update shifts the tile by {@code direction.getX()} and {@code direction.getY()} values.
     * </p>
     *
     * @param con       the database connection.
     * @param tileId    the ID of the tile to move.
     * @param direction the direction to move the tile.
     * @throws SQLException if no tile is updated or a database error occurs.
     */
    public void moveTile(Connection con, int tileId, Direction direction) throws SQLException {
        try (Statement statement = update(con, MOVE_TILE, direction.getX(), direction.getY(), tileId)) {
            int rowsUpdated = statement.getUpdateCount();
            if (rowsUpdated == 0) {
                throw new SQLException("No tile updated for id " + tileId);
            }
        }
    }

    public void deleteTilesByBoardId(Connection con, int boardId) throws SQLException {
        try (Statement statement = update(con, DELETE_TILES_BY_BOARD_ID, boardId)) {
            int rowsUpdated = statement.getUpdateCount();
            if (rowsUpdated == 0) {
                throw new SQLException("No tile updated for id " + boardId);
            }
        }
    }

    /**
     * Maps the current row of a {@link ResultSet} to a {@link Tile} object.
     * <p>
     * This method expects the result set to be positioned at the start.
     * If no rows are present, {@code null} is returned.
     * </p>
     *
     * @param result the result set containing tile data.
     * @return a {@link Tile} object, or {@code null} if the result set is empty.
     * @throws SQLException if a database access error occurs.
     */
    public Tile mapToObject(ResultSet result) throws SQLException {
        return new Tile(
                result.getInt("id"),
                result.getInt("width"),
                result.getInt("height"),
                result.getInt("x"),
                result.getInt("y"),
                result.getBoolean("winning"),
                result.getInt("board_id")
        );
    }
}
