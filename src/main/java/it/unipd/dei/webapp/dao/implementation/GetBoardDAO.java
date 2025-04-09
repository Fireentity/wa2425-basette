package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.BoardTable;
import it.unipd.dei.webapp.dao.tables.TileTable;
import it.unipd.dei.webapp.resource.entities.Board;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * DAO implementation to retrieve the board along with its associated tiles for a specified match.
 * This DAO delegates the database operation to an instance of {@link BoardTable}.
 */
public final class GetBoardDAO extends AbstractDAO<Board> {

    /**
     * The ID of the match whose board must be retrieved.
     */
    private final int matchId;

    /**
     * The {@link BoardTable} instance used for accessing board data.
     */
    private final BoardTable boardTable = new BoardTable(new TileTable());

    /**
     * Constructs a new {@code GetBoardDAO}.
     *
     * @param con     the active database connection.
     * @param matchId the ID of the match whose board is being requested.
     */
    public GetBoardDAO(final Connection con, final int matchId) {
        super(con);
        this.matchId = matchId;
    }

    /**
     * Retrieves the board associated with the given {@code matchId} from the database.
     * <p>
     * The method sets the retrieved {@link Board} as the output parameter for this DAO.
     * If no board is found, an exception is thrown.
     * </p>
     *
     * @throws SQLException if a database error occurs during board retrieval.
     */
    @Override
    protected void doAccess() throws Exception {
        try {
            outputParam = boardTable.getBoardByMatchId(con, matchId).orElseThrow();
        } catch (SQLException e) {
            LOGGER.error("Error retrieving board for match id {}.", matchId, e);
            throw e;
        }
    }
}
