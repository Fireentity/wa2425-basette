package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.MatchTable;

import java.sql.Connection;
import java.sql.SQLException;

public class CanAccessMatchDAO extends AbstractDAO<Boolean> {

    private final MatchTable matchTable = new MatchTable();

    private final int matchId;
    private final int userId;

    /**
     * Creates a new FinishMatchDAO.
     *
     * @param con the database connection.
     * @param matchId the match identifier to be finished.
     */
    public CanAccessMatchDAO(final Connection con, int matchId, int userId) {
        super(con);
        this.matchId = matchId;
        this.userId = userId;
    }

    @Override
    protected void doAccess() throws Exception {
        try {
            this.outputParam = matchTable.canAccessMatch(con, matchId, userId);
            LOGGER.info("Match finished for match id {}.", matchId);
        } catch (SQLException e) {
            LOGGER.error("Error finishing match for match id {}.", matchId, e);
            throw e;
        }
    }
}