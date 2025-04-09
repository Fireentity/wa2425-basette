package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.MatchTable;
import it.unipd.dei.webapp.resource.entities.Match;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * DAO implementation to retrieve a Match record.
 * This DAO delegates the operation to an instance of {@link MatchTable}.
 */
public final class GetMatchDAO extends AbstractDAO<Match> {

    private final int matchId;
    private final MatchTable matchTable;

    /**
     * Creates a new GetMatchDAO.
     *
     * @param con the database connection.
     * @param matchId the identifier of the match to retrieve.
     */
    public GetMatchDAO(final Connection con, final int matchId, MatchTable matchTable) {
        super(con);
        this.matchId = matchId;
        this.matchTable = matchTable;
    }

    @Override
    protected void doAccess() throws Exception {
        try {
            outputParam = matchTable.getMatchById(con, matchId).orElseThrow();
        } catch (SQLException e) {
            LOGGER.error("Error retrieving match for id {}.", matchId, e);
            throw e;
        }
    }
}
