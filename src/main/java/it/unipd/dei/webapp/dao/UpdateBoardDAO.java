package it.unipd.dei.webapp.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * DAO implementation to update a board tile's position in the database.
 *
 * <p>
 * This DAO updates the coordinates (x and y) of a tile on the board associated with a match.
 * It executes an SQL UPDATE on the {@code klotski.board_tiles} table, setting new values for
 * the {@code x} and {@code y} fields for the tile identified by the given board match identifier
 * and tile identifier.
 * </p>
 *
 * @author 
 * @version 1.00
 * @since 1.00
 */
public final class UpdateBoardDAO extends AbstractDAO<Void> {

    // SQL statement to update the board tile coordinates.
    private static final String STATEMENT =
            "UPDATE klotski.board_tiles SET x = ?, y = ? WHERE board_match_id = ? AND tile_id = ?;";

    private final int boardMatchId;
    private final int tileId;
    private final int newX;
    private final int newY;

    /**
     * Creates a new UpdateBoardDAO.
     *
     * @param con the connection to the database.
     * @param boardMatchId the match identifier representing the board.
     * @param tileId the identifier of the tile to be updated.
     * @param newX the new x coordinate of the tile.
     * @param newY the new y coordinate of the tile.
     */
    public UpdateBoardDAO(final Connection con, int boardMatchId, int tileId, int newX, int newY) {
        super(con);
        this.boardMatchId = boardMatchId;
        this.tileId = tileId;
        this.newX = newX;
        this.newY = newY;
    }

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement ps = null;
        try {
            // Prepare the SQL update statement.
            ps = con.prepareStatement(STATEMENT);
            // Bind the new coordinates and identifiers to the statement.
            ps.setInt(1, newX);
            ps.setInt(2, newY);
            ps.setInt(3, boardMatchId);
            ps.setInt(4, tileId);

            // Execute the update query.
            int rowsUpdated = ps.executeUpdate();
            if (rowsUpdated == 0) {
                // Log a warning if no board tile record was updated.
                LOGGER.warn("No board tile updated for boardMatchId %d and tileId %d.", boardMatchId, tileId);
            }
        } finally {
            // Ensure that the PreparedStatement is closed to free up resources.
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    LOGGER.error("Error closing PreparedStatement in UpdateBoardDAO", e);
                }
            }
        }
    }
}
