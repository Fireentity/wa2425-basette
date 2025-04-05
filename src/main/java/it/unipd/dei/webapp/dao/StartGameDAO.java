package it.unipd.dei.webapp.dao;


import it.unipd.dei.webapp.resource.entities.Tile;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public final class StartGameDAO extends AbstractDAO<Integer> {

    private final int startConfigurationId;
    private final int userId;
    private final List<Tile> boardTiles;

    /**
     * Creates a new StartGameDAO that inserts a match record, its board, and associated board tiles.
     *
     * @param con the connection to the database.
     * @param startConfigurationId the starting configuration identifier.
     * @param userId the id of the user starting the game.
     * @param boardTiles the list of tiles for the starting board configuration.
     */
    public StartGameDAO(final Connection con, int startConfigurationId, int userId, List<Tile> boardTiles) {
        super(con);
        this.startConfigurationId = startConfigurationId;
        this.userId = userId;
        this.boardTiles = boardTiles;
    }

    @Override
    protected void doAccess() throws Exception {
        // Begin a transaction by disabling auto-commit.
        con.setAutoCommit(false);
        int matchId;
        try {
            // Insert a new match record and get the generated id.
            final String insertMatchSQL =
                    "INSERT INTO klotski.matches (finished, start_configuration_id, user_id) " +
                            "VALUES (?, ?, ?) RETURNING id;";
            try (PreparedStatement psMatch = con.prepareStatement(insertMatchSQL)) {
                psMatch.setBoolean(1, false);
                psMatch.setInt(2, startConfigurationId);
                psMatch.setInt(3, userId);
                try (ResultSet rs = psMatch.executeQuery()) {
                    if (rs.next()) {
                        matchId = rs.getInt("id");
                    } else {
                        throw new SQLException("Failed to insert match and retrieve its id.");
                    }
                }
            }

            // Insert the board record associated with the match.
            final String insertBoardSQL =
                    "INSERT INTO klotski.boards (match_id) VALUES (?);";
            try (PreparedStatement psBoard = con.prepareStatement(insertBoardSQL)) {
                psBoard.setInt(1, matchId);
                psBoard.executeUpdate();
            }

            // Insert each board tile into the board_tiles table.
            final String insertTileSQL =
                    "INSERT INTO klotski.board_tiles (board_match_id, x, y, width, height, winning) " +
                            "VALUES (?, ?, ?, ?, ?, ?);";
            try (PreparedStatement psTile = con.prepareStatement(insertTileSQL)) {
                for (Tile tile : boardTiles) {
                    psTile.setInt(1, matchId);
                    psTile.setInt(2, tile.getX());
                    psTile.setInt(3, tile.getY());
                    psTile.setInt(4, tile.getWidth());
                    psTile.setInt(5, tile.getHeight());
                    psTile.setBoolean(6, tile.isWinning());
                    psTile.addBatch();
                }
                psTile.executeBatch();
            }

            // Commit the transaction.
            con.commit();
            // Set the output parameter to the newly created match id.
            outputParam = matchId;
        } catch (Exception e) {
            // Roll back the transaction if any error occurs.
            con.rollback();
            throw e;
        } finally {
            // Restore auto-commit mode.
            con.setAutoCommit(true);
        }
    }
}
