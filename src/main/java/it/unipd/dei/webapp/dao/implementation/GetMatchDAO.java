package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.MatchTable;
import it.unipd.dei.webapp.resource.entities.Match;

import java.sql.Connection;
import java.sql.SQLException;


/**
 * Data Access Object (DAO) responsible for retrieving a specific {@link Match}
 * entity from the database by its unique identifier.
 * <p>
 * Delegates the query to the {@link MatchTable} helper class.
 */
public final class GetMatchDAO extends AbstractDAO<Match> {

    /**
     * The ID of the match to retrieve.
     */
    private final int matchId;

    /**
     * Helper object for performing operations on the {@code match} table.
     */
    private final MatchTable matchTable;

    /**
     * Constructs a new {@code GetMatchDAO} with the given connection and match ID.
     *
     * @param con        the connection to the database.
     * @param matchId    the identifier of the match to retrieve.
     * @param matchTable the helper instance for match-related database operations.
     */
    public GetMatchDAO(final Connection con, final int matchId, MatchTable matchTable) {
        super(con);
        this.matchId = matchId;
        this.matchTable = matchTable;
    }

    /**
     * Executes the database operation to retrieve the match corresponding to {@code matchId}.
     * <p>
     * Sets the result in {@code outputParam}, or throws an exception if the match does not exist.
     *
     * @throws SQLException if the database access fails.
     */
    @Override
    protected void doAccess() throws Exception {
        try {
            outputParam = matchTable.getMatchById(con, matchId);
        } catch (SQLException e) {
            LOGGER.error("Error retrieving match for id {}.", matchId, e);
            throw e;
        }
    }
}
