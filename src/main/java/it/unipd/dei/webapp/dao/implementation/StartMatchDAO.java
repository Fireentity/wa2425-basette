package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.config.BoardConfig;
import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.BoardTable;
import it.unipd.dei.webapp.dao.tables.MatchTable;
import it.unipd.dei.webapp.dao.tables.TileTable;
import it.unipd.dei.webapp.providers.TableProvider;
import it.unipd.dei.webapp.resource.entities.Match;

import java.sql.Connection;

public class StartMatchDAO extends AbstractDAO<Match> {
    private final MatchTable matchTable;
    private final BoardTable boardTable;
    private final BoardConfig boardConfig;
    private final TileTable tileTable;
    private final int userId;
    /**
     * Creates a new DAO object.
     *
     * @param con the connection to be used for accessing the database.
     */
    public StartMatchDAO(Connection con, TableProvider tableProvider, BoardConfig boardConfig, int userId) {
        super(con);
        boardTable = tableProvider.getBoardTable();
        matchTable = tableProvider.getMatchTable();
        tileTable = tableProvider.getTileTable();
        this.boardConfig = boardConfig;
        this.userId = userId;
    }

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
        tileTable.insertTiles(con, boardId, boardConfig.getTiles());

        int matchId = matchTable.insertMatch(con, false, boardId, initialBoardId, userId);

        this.outputParam = matchTable.getMatchById(con, matchId).orElseThrow();
        con.commit();
    }
}
