package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resource.entities.Tile;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO implementation to retrieve the board tiles for a specified match.
 *
 * <p>
 * This DAO queries the {@code klotski.board_tiles} table for all tiles associated with the
 * given board match identifier (which corresponds to the match). It returns a list of
 * {@link Tile} objects representing the current configuration of the board.
 * </p>
 *
 * @author 
 * @version 1.00
 * @since 1.00
 */
public final class GetBoardDAO extends AbstractDAO<List<Tile>> {

    // SQL statement to retrieve board tiles for a specific board (match)
    private static final String STATEMENT =
            "SELECT id, board_match_id, tile_id, x, y, width, height, winning " +
            "FROM klotski.board_tiles " +
            "WHERE board_match_id = ?;";

    /**
     * The match identifier used as board identifier.
     */
    private final int boardMatchId;

    /**
     * Creates a new GetBoardDAO.
     *
     * @param con the connection to the database.
     * @param boardMatchId the identifier of the board (match) for which to retrieve the tiles.
     */
    public GetBoardDAO(final Connection con, final int boardMatchId) {
        super(con);
        this.boardMatchId = boardMatchId;
    }

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            // Prepare the SQL query using the boardMatchId parameter.
            ps = con.prepareStatement(STATEMENT);
            ps.setInt(1, boardMatchId);

            // Execute the query.
            rs = ps.executeQuery();

            // List to store the retrieved board tiles.
            List<Tile> boardTiles = new ArrayList<>();

            // Process the result set, creating a BoardTile for each row.
            while (rs.next()) {
                int id = rs.getInt("id");
                int boardMatchIdResult = rs.getInt("board_match_id");
                int x = rs.getInt("x");
                int y = rs.getInt("y");
                int width = rs.getInt("width");
                int height = rs.getInt("height");
                boolean winning = rs.getBoolean("winning");

                // Create a new BoardTile record and add it to the list.
                Tile boardTile = new Tile(id, width, height, x, y, winning, boardMatchIdResult);
                boardTiles.add(boardTile);
            }
            // Set the output parameter to the list of board tiles.
            outputParam = boardTiles;
        } finally {
            // Ensure the ResultSet is closed to avoid resource leaks.
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    LOGGER.error("Error closing ResultSet in GetBoardDAO", e);
                }
            }
            // Ensure the PreparedStatement is closed to free resources.
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    LOGGER.error("Error closing PreparedStatement in GetBoardDAO", e);
                }
            }
        }
    }
}
