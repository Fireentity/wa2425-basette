package it.unipd.dei.webapp.providers;

import it.unipd.dei.webapp.dao.tables.BoardTable;
import it.unipd.dei.webapp.dao.tables.MatchTable;
import it.unipd.dei.webapp.dao.tables.TileTable;
import it.unipd.dei.webapp.dao.tables.UserTable;

public class PostgreTableProvider implements TableProvider {
    private final TileTable tileTable = new TileTable();
    private final BoardTable boardTable = new BoardTable(tileTable);
    private final MatchTable matchTable = new MatchTable();
    private final UserTable userTable = new UserTable();

    @Override
    public TileTable getTileTable() {
        return tileTable;
    }

    @Override
    public BoardTable getBoardTable() {
        return boardTable;
    }

    @Override
    public MatchTable getMatchTable() {
        return matchTable;
    }

    @Override
    public UserTable getUserTable() {
        return userTable;
    }
}
