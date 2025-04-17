package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.BoardTable;
import it.unipd.dei.webapp.resource.entities.Board;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * DAO implementation to retrieve the board for a specified match.
 * This DAO delegates the database operation to an instance of {@link BoardTable}.
 */
public final class GetBoardDAO extends AbstractDAO<Board> {

    /**
     * The ID of the board to be retrieved.
     */
    private final int boardId;

    /**
     * The {@link BoardTable} instance used for accessing board data.
     */
    private final BoardTable boardTable;

    /**
     * Constructs a new {@code GetBoardDAO}.
     *
     * @param con     the active database connection.
     * @param boardId the ID of the match whose board is being requested.
     */
    public GetBoardDAO(final Connection con, final int boardId) {
        super(con);
        this.boardId = boardId;
        this.boardTable = new BoardTable();
    }

    /**
     * Retrieves the board associated with the given {@code boardId} from the database.
     * <p>
     * The method sets the retrieved {@link Board} as the output parameter for this DAO.
     * If no board is found, null is returned.
     * </p>
     *
     * @throws SQLException if a database error occurs during board retrieval.
     */
    @Override
    protected void doAccess() throws Exception {
        outputParam = boardTable.getBoardById(con, boardId);
    }
}
