package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.BoardTable;
import it.unipd.dei.webapp.dao.tables.MoveTable;
import it.unipd.dei.webapp.resource.entities.Move;

import java.sql.Connection;
import java.util.List;

/**
 * Data Access Object (DAO) for retrieving all data needed to replay a match.
 * <p>
 * This class queries the database to fetch:
 * <ul>
 *     <li>The current state of the board for a given match</li>
 *     <li>The sequence of all moves made during the match</li>
 * </ul>
 * The result is list of in a {@link Move} object.
 * </p>
 *
 * <p>
 * This DAO is intended for use in the replay feature of the Klotski game,
 * enabling full reconstruction of a past match state and history.
 * </p>
 */
public final class ReplayDAO extends AbstractDAO<List<Move>> {

    /**
     * The ID of the match for which to retrieve board and move data.
     */
    private final int matchId;

    /**
     * Data access layer for board and associated tiles.
     */
    private final BoardTable boardTable = new BoardTable();

    /**
     * Data access layer for move history.
     */
    private final MoveTable moveTable = new MoveTable();

    /**
     * Creates a new {@code ReplayDAO} for retrieving replay data.
     *
     * @param con     the database connection to use.
     * @param matchId the ID of the match to replay.
     */
    public ReplayDAO(final Connection con, int matchId) {
        super(con);
        this.matchId = matchId;
    }

    /**
     * Retrieves the board and move history for the specified match.
     * <p>
     * This method sets the connection to manual commit mode, retrieves the
     * board via {@link BoardTable#getBoardById(Connection, int)}, and
     * the list of moves via {@link MoveTable#getMovesByMatchId(Connection, int)}.
     * The data is a list of {@link Move} object and stored in
     * the output parameter.
     * </p>
     *
     * @throws Exception if any database access error occurs.
     */
    @Override
    protected void doAccess() throws Exception {
        con.setAutoCommit(false);

        // Store result in output parameter
        outputParam = moveTable.getMovesByMatchId(con, matchId);

        con.commit();
    }
}
