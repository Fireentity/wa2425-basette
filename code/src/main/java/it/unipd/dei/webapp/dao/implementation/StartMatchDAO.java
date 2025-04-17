package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.BoardTable;
import it.unipd.dei.webapp.dao.tables.MatchTable;
import it.unipd.dei.webapp.dao.tables.TileTable;
import it.unipd.dei.webapp.resource.config.BoardConfig;
import it.unipd.dei.webapp.resource.entities.Match;

import java.sql.Connection;

/**
 * Data Access Object (DAO) responsible for starting a new Klotski match.
 * <p>
 * This DAO handles:
 * <ul>
 *     <li>Inserting the current and initial boards into the database</li>
 *     <li>Inserting tiles for both board instances</li>
 *     <li>Linking the user and boards to create a new {@link Match}</li>
 * </ul>
 * It uses a {@link BoardConfig} to define the layout of the starting board.
 */
public class StartMatchDAO extends AbstractDAO<Match> {

    /**
     * DAO helper for accessing the {@code match} table.
     */
    private final MatchTable matchTable;

    /**
     * DAO helper for accessing the {@code board} table.
     */
    private final BoardTable boardTable;

    /**
     * The configuration object that defines the board's dimensions and initial tile layout.
     */
    private final BoardConfig boardConfig;

    /**
     * DAO helper for accessing the {@code tile} table.
     */
    private final TileTable tileTable;

    /**
     * The ID of the user starting the match.
     */
    private final int userId;

    /**
     * Creates a new {@code StartMatchDAO} used to start a fresh Klotski match for a user.
     *
     * @param con         the database connection.
     * @param boardConfig the configuration for the initial and active boards.
     * @param userId      the ID of the user starting the match.
     */
    public StartMatchDAO(Connection con, BoardConfig boardConfig, int userId) {
        super(con);
        boardTable = new BoardTable();
        matchTable = new MatchTable();
        tileTable = new TileTable();
        this.boardConfig = boardConfig;
        this.userId = userId;
    }

    /**
     * Performs the full setup for a new match:
     * <ol>
     *     <li>Creates the active and initial board records with the same configuration</li>
     *     <li>Inserts tile positions for both boards</li>
     *     <li>Creates a new match linked to the boards and user</li>
     *     <li>Returns the created {@link Match} in {@code outputParam}</li>
     * </ol>
     *
     * @throws Exception if any part of the database operation fails. The transaction is rolled back on error.
     */
    @Override
    protected void doAccess() throws Exception {
        con.setAutoCommit(false);

        int boardId = boardTable.insertBoard(con,
                boardConfig.getWidth(),
                boardConfig.getHeight(),
                boardConfig.getExitX(),
                boardConfig.getExitY());
        tileTable.insertTiles(con, boardId, boardConfig.getTiles());
        int initialBoardId = boardTable.insertBoard(con,
                boardConfig.getWidth(),
                boardConfig.getHeight(),
                boardConfig.getExitX(),
                boardConfig.getExitY());
        tileTable.insertTiles(con, initialBoardId, boardConfig.getTiles());

        int matchId = matchTable.insertMatch(con, false, boardId, initialBoardId, userId);

        this.outputParam = matchTable.getMatchById(con, matchId);
        con.commit();
    }
}
