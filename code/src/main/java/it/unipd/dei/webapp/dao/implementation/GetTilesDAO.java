package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.TileTable;
import it.unipd.dei.webapp.resource.entities.Tile;

import java.sql.Connection;
import java.util.List;

/**
 * Data Access Object (DAO) responsible for retrieving the list of {@link Tile} entities
 * currently present on the board of a specific match.
 * <p>
 * This DAO delegates the retrieval operation to the {@link TileTable} helper class.
 */
public class GetTilesDAO extends AbstractDAO<List<Tile>> {

    /**
     * Helper object for interacting with the {@code tile} table in the database.
     */
    private final TileTable tileTable;

    /**
     * The ID of the board whose tiles should be retrieved.
     */
    private final int boardId;

    /**
     * Constructs a new {@code GetTilesDAO} instance for retrieving all tiles
     * currently placed on the board of the given match.
     *
     * @param con     the database connection.
     * @param boardId the identifier of the match whose board tiles are to be fetched.
     */
    public GetTilesDAO(Connection con, int boardId) {
        super(con);
        this.tileTable = new TileTable();
        this.boardId = boardId;
    }

    /**
     * Executes the database operation to retrieve all tiles associated
     * with the current board of the specified match.
     * <p>
     * The result is stored in {@code outputParam}.
     *
     * @throws Exception if a database access error occurs.
     */
    @Override
    protected void doAccess() throws Exception {
        this.outputParam = tileTable.getTilesByBoardId(con, boardId);
    }
}
