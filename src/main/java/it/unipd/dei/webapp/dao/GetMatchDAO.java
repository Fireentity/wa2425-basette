package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resource.entities.Match;

import java.sql.*;

/**
 * DAO implementation to retrieve a Match record.
 */
public final class GetMatchDAO extends AbstractDAO<Match> {

    // SQL statement: note that we select the columns required to create a Match.
    private static final String STATEMENT = 
            "SELECT m.id, m.created_at, m.updated_at, m.finished, m.start_configuration_id, m.player_id " +
            "FROM klotski.matches m " +
            "JOIN klotski.moves moves ON m.id = moves.match_id " +
            "WHERE m.id = ?";

    private final int matchId;

    /**
     * Creates a new GetMatchDAO.
     *
     * @param con     the connection to the database.
     * @param matchId the UUID of the match to retrieve.
     */
    public GetMatchDAO(final Connection con, final int matchId) {
        super(con);
        this.matchId = matchId;
    }

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            // Prepare the statement
            ps = con.prepareStatement(STATEMENT);
            // Bind the matchId parameter. The third parameter is SQL type OTHER for UUID.
            ps.setInt(1, matchId);

            // Execute the query
            rs = ps.executeQuery();

            // Process the result set; we assume one match is expected.
            if (rs.next()) {
                // Extract each field from the result set.
                int id = rs.getInt("id");
                Timestamp createdAt = rs.getTimestamp("created_at");
                Timestamp updatedAt = rs.getTimestamp("updated_at");
                boolean finished = rs.getBoolean("finished");
                int startConfigurationId = rs.getInt("start_configuration_id");
                int playerId = rs.getInt("user_id");

                // Set the output parameter with a new Match record.
                outputParam = new Match(id, createdAt, updatedAt, finished, startConfigurationId, playerId);
            }
        } finally {
            // Ensure result set and prepared statement are closed
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    LOGGER.error("Error closing ResultSet", e);
                }
            }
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
