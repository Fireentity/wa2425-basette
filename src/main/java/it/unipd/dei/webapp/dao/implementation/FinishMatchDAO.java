package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.MatchTable;

import java.sql.Connection;
import java.sql.SQLException;

public final class FinishMatchDAO extends AbstractDAO<Void> {

    private final MatchTable matchTable;

    private final int matchId;

    /**
     * Creates a new FinishMatchDAO.
     *
     * @param con the database connection.
     * @param matchId the match identifier to be finished.
     */
    public FinishMatchDAO(final Connection con, MatchTable matchTable, int matchId) {
        super(con);
        this.matchTable = matchTable;
        this.matchId = matchId;
    }

    @Override
    protected void doAccess() throws Exception {
        try {
            matchTable.finishMatch(con, matchId);
            LOGGER.info("Match finished for match id {}.", matchId);
        } catch (SQLException e) {
            LOGGER.error("Error finishing match for match id {}.", matchId, e);
            throw e;
        }
    }
}
