package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resource.entities.Move;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * DAO implementation to insert a new Move record into the database.
 */
public final class InsertMoveDAO extends AbstractDAO<Void> {

    // SQL statement to insert a new move.
    private static final String STATEMENT =
            "INSERT INTO klotski.moves " +
            "(direction, tile_id, match_id) " +
            "VALUES (?, ?, ?);";

    private final Move move;

    /**
     * Creates a new InsertMoveDAO.
     *
     * @param con  the connection to the database.
     * @param move the Move record containing the data to be inserted.
     */
    public InsertMoveDAO(final Connection con, final Move move) {
        super(con);
        this.move = move;
    }

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement ps = null;
        try {
            // Prepare the statement
            ps = con.prepareStatement(STATEMENT);
            // Bind the parameters from the Move record
            ps.setShort(1, move.getDirection());
            ps.setInt(2, move.getTileId());
            ps.setInt(3, move.getMatchId());

            // Execute the update (INSERT) query
            ps.executeUpdate();
        } finally {
            // Ensure that the PreparedStatement is closed to free up resources.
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
