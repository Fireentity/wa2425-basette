package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resource.entities.Move;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO implementation to retrieve a Move record from the database.
 *
 * <p>
 * This DAO retrieves a move record by its identifier from the
 * {@code klotski.moves} table. Since the board hash is no longer part of the schema,
 * only the move's id, direction, tileId, and matchId are retrieved.
 * </p>
 *
 * @author
 * @version 1.00
 * @since 1.00
 */
public final class GetMoveDAO extends AbstractDAO<Move> {

    // SQL statement to retrieve a move by its id.
    private static final String STATEMENT =
            "SELECT direction, tile_id, match_id FROM klotski.moves WHERE id = ?";

    /**
     * The identifier of the move to be retrieved.
     */
    private final int moveId;

    /**
     * Creates a new GetMoveDAO.
     *
     * @param con    the connection to the database.
     * @param moveId the identifier of the move to retrieve.
     */
    public GetMoveDAO(final Connection con, final int moveId) {
        super(con);
        this.moveId = moveId;
    }

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            // Prepare the SQL statement.
            ps = con.prepareStatement(STATEMENT);
            // Bind the moveId parameter.
            ps.setInt(1, moveId);

            // Execute the query.
            rs = ps.executeQuery();

            // Process the result set; we assume that only one move is expected.
            if (rs.next()) {
                Short direction = rs.getShort("direction");
                int tileId = rs.getInt("tile_id");
                int matchId = rs.getInt("match_id");

                // Set the output parameter with a new Move record.
                outputParam = new Move(direction, tileId, matchId);
            }
        } finally {
            // Ensure the ResultSet is closed to prevent resource leaks.
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    LOGGER.error("Error closing ResultSet", e);
                }
            }
            // Ensure the PreparedStatement is closed.
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    LOGGER.error("Error closing PreparedStatement", e);
                }
            }
        }
    }
}
