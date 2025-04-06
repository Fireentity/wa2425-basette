package it.unipd.dei.webapp.dao.tables;

import it.unipd.dei.webapp.config.TileConfig;
import it.unipd.dei.webapp.dao.Table;
import it.unipd.dei.webapp.game.Direction;
import it.unipd.dei.webapp.resource.entities.Tile;
import org.intellij.lang.annotations.Language;

import java.sql.*;
import java.util.List;

public class TileTable implements Table {

    // SQL statement for inserting a tile
    @Language("SQL")
    private static final String INSERT_TILE =
            "INSERT INTO klotski.board_tiles (board_id, x, y, width, height, winning) VALUES (?, ?, ?, ?, ?, ?);";

    // SQL statement for moving a tile by updating its coordinates
    @Language("SQL")
    private static final String MOVE_TILE =
            "UPDATE klotski.board_tiles SET x = x + ?, y = y + ? WHERE id = ?;";

    /**
     * Inserts a list of tiles for the board identified by matchId.
     *
     * @param boardId the board identifier
     * @param tiles   the list of tiles to be inserted
     * @throws SQLException if an error occurs during the insertion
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

    /**
     * Updates the position of a tile by shifting it by offsetX and offsetY.
     *
     * @param tileId       the identifier of the tile to update
     * @param direction    the direction where to move the tile
     * @throws SQLException if an error occurs during the update
     */
    public void moveTile(Connection con, int tileId, Direction direction) throws SQLException {
        try (Statement statement = update(con, MOVE_TILE, direction.getX(), direction.getY(), tileId)) {
            int rowsUpdated = statement.getUpdateCount();
            if (rowsUpdated == 0) {
                throw new SQLException("No tile updated for id " + tileId);
            }
        }
    }

    public Tile mapToObject(ResultSet result) throws SQLException {
        if(!result.next()) {
            return null;
        }

        return new Tile(
                result.getInt( "tile_id"),
                result.getInt("tile_width"),
                result.getInt("tile_height"),
                result.getInt("tile_x"),
                result.getInt("tile_y"),
                result.getBoolean("tile_winning"),
                result.getInt("tile_board_id")
        );
    }
}
