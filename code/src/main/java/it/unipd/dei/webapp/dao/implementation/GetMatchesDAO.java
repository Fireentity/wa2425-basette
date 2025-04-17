package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.MatchTable;
import it.unipd.dei.webapp.dao.tables.UserTable;
import it.unipd.dei.webapp.exceptions.UserNotFoundException;
import it.unipd.dei.webapp.resource.entities.Match;

import java.sql.Connection;
import java.util.List;

/**
 * Data Access Object (DAO) for retrieving a paginated list of {@link Match} records
 * associated with a specific user.
 * <p>
 * This DAO uses the {@link MatchTable} to perform queries and supports pagination
 * through page number and page size parameters.
 */
public class GetMatchesDAO extends AbstractDAO<List<Match>> {

    /**
     * Helper for interacting with the {@code match} table in the database.
     */
    private final MatchTable matchTable = new MatchTable();

    private final UserTable userTable = new UserTable();

    /**
     * The ID of the user whose matches should be retrieved.
     */
    private final int userId;

    /**
     * The number of the page to retrieve (starting from 0 or 1, depending on implementation).
     */
    private final int pageNumber;

    /**
     * The number of matches to retrieve per page.
     */
    private final int pageSize;

    /**
     * Creates a new {@code GetMatchesDAO} to retrieve a paginated list of matches
     * associated with a specific user.
     *
     * @param con        the database connection.
     * @param userId     the identifier of the user whose matches are being retrieved.
     * @param pageNumber the number of the page to fetch.
     * @param pageSize   the number of items per page.
     */
    public GetMatchesDAO(Connection con, int userId, int pageNumber, int pageSize) {
        super(con);
        this.userId = userId;
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    /**
     * Executes the query to retrieve the list of {@link Match} instances for the given user,
     * using pagination based on {@code pageNumber} and {@code pageSize}.
     * <p>
     * The result is stored in the {@code outputParam}.
     *
     * @throws Exception if a database access error occurs.
     */
    @Override
    protected void doAccess() throws Exception {
        boolean exists = userTable.userExists(con, userId);
        if(!exists) {
            throw new UserNotFoundException("Unable to find user " + userId);
        }
        this.outputParam = matchTable.getMatches(con, userId, pageNumber, pageSize);
    }
}
