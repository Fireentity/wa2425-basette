package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.MatchTable;

import java.sql.Connection;

/**
 * Data Access Object (DAO) that checks whether a specific user
 * has access to a given match.
 * <p>
 * This is typically used to authorize user actions on protected
 * resources related to a match, such as viewing the board or making moves.
 */
public class CanAccessMatchDAO extends AbstractDAO<Boolean> {

    /**
     * Helper class to interact with the {@code match} table in the database.
     */
    private final MatchTable matchTable = new MatchTable();

    /**
     * The unique identifier of the match to be accessed.
     */
    private final int matchId;

    /**
     * The unique identifier of the user attempting to access the match.
     */
    private final int userId;

    /**
     * Creates a new {@code CanAccessMatchDAO} instance for verifying access permissions.
     *
     * @param con     the database connection.
     * @param matchId the match identifier.
     * @param userId  the user identifier.
     */
    public CanAccessMatchDAO(final Connection con, int matchId, int userId) {
        super(con);
        this.matchId = matchId;
        this.userId = userId;
    }

    /**
     * Performs the database access operation to determine if the specified user
     * has permission to access the specified match.
     * <p>
     * Sets the {@code outputParam} to {@code true} if access is allowed,
     * or {@code false} otherwise.
     *
     * @throws Exception if a database error occurs.
     */
    @Override
    protected void doAccess() throws Exception {
        this.outputParam = matchTable.canAccessMatch(con, matchId, userId);
    }
}