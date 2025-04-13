package it.unipd.dei.webapp.dao.implementation;

import it.unipd.dei.webapp.dao.AbstractDAO;
import it.unipd.dei.webapp.dao.tables.MatchTable;
import it.unipd.dei.webapp.resource.entities.Match;

import java.sql.Connection;

public class GetLastUnfinishedMatch extends AbstractDAO<Match> {
    private final MatchTable matchTable;
    private final int userId;

    /**
     * Creates a new DAO object.
     *
     * @param con the connection to be used for accessing the database.
     */
    public GetLastUnfinishedMatch(Connection con, int userId) {
        super(con);
        this.matchTable = new MatchTable();
        this.userId = userId;
    }

    @Override
    protected void doAccess() throws Exception {
        this.outputParam = matchTable.getLastUnfinishedMatchByUserId(con, userId);
    }
}
