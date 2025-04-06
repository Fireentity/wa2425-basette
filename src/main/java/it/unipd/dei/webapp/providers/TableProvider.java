package it.unipd.dei.webapp.providers;

import it.unipd.dei.webapp.dao.tables.BoardTable;
import it.unipd.dei.webapp.dao.tables.MatchTable;
import it.unipd.dei.webapp.dao.tables.TileTable;
import it.unipd.dei.webapp.dao.tables.UserTable;

public interface TableProvider {
    TileTable getTileTable();

    BoardTable getBoardTable();

    MatchTable getMatchTable();

    UserTable getUserTable();
}
