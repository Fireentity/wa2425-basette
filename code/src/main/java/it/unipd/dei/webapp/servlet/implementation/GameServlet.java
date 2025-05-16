package it.unipd.dei.webapp.servlet.implementation;

import it.unipd.dei.webapp.dao.implementation.GetBoardDAO;
import it.unipd.dei.webapp.dao.implementation.GetLastUnfinishedMatch;
import it.unipd.dei.webapp.dao.implementation.GetTilesDAO;
import it.unipd.dei.webapp.dao.tables.MatchTable;
import it.unipd.dei.webapp.resource.config.BoardConfig;
import it.unipd.dei.webapp.resource.config.BoardMapConfig;
import it.unipd.dei.webapp.resource.entities.Board;
import it.unipd.dei.webapp.resource.entities.Match;
import it.unipd.dei.webapp.resource.entities.Tile;
import it.unipd.dei.webapp.resource.entities.User;
import it.unipd.dei.webapp.rest.resources.RoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePatternBuilder;
import it.unipd.dei.webapp.servlet.AbstractConfigDatabaseServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public final class GameServlet extends AbstractConfigDatabaseServlet {

    private static final RoutePattern URL_PATTERN = RoutePatternBuilder.create()
            .fixed("game")
            .queryParamString("configId")
            .build();

    private static final Logger LOGGER = LogManager.getLogger(GameServlet.class);

    private static final String VIEW_GAME_JSP      = "/WEB-INF/views/game.jsp";
    private static final String VIEW_INIT_GAME_JSP = "/WEB-INF/views/start-match.jsp";

    private BoardMapConfig boardsConfig;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        try {
            boardsConfig = loadConfig(BoardMapConfig::fromJSON, "boards.json");
        } catch (IOException e) {
            throw new ServletException("Unable to load board configurations", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        boardsConfig = loadConfig(BoardMapConfig::fromJSON, "boards.json");
        HttpSession session = req.getSession(false);
        if (session == null) {
            res.sendRedirect(req.getContextPath() + "/html/login.html");
            return;
        }
        User user = (User) session.getAttribute("user");

        try {
            Match match;

            // Check if a specific match ID was requested
            String matchIdParam = req.getParameter("matchId");

            if (matchIdParam != null && !matchIdParam.isEmpty()) {
                try {
                    // Parse and load the specific match by ID
                    int matchId = Integer.parseInt(matchIdParam);
                    MatchTable matchTable = new MatchTable();
                    match = matchTable.getMatchById(getConnection(), matchId);

                    // Verify this match belongs to the current user
                    if (match == null || match.getUserId() != user.id()) {
                        LOGGER.warn("User {} attempted to access match {} which doesn't exist or doesn't belong to them",
                                user.id(), matchId);
                        // Fall back to default behavior
                        match = new GetLastUnfinishedMatch(getConnection(), user.id())
                                .access().getOutputParam();
                    }
                } catch (NumberFormatException e) {
                    LOGGER.warn("Invalid match ID format: {}", matchIdParam);
                    // Fall back to default behavior if ID isn't a valid number
                    match = new GetLastUnfinishedMatch(getConnection(), user.id())
                            .access().getOutputParam();
                }
            } else {
                // No specific match requested, get the last unfinished one as before
                match = new GetLastUnfinishedMatch(getConnection(), user.id())
                        .access().getOutputParam();
            }

            // If no match is available, redirect to start a new one
            if (match == null) {
                res.sendRedirect(req.getContextPath() + "/game/start");
                return;
            }

            // Load the board and tiles for the selected match
            Board board = new GetBoardDAO(getConnection(), match.getBoardId())
                    .access().getOutputParam();
            List<Tile> tiles = new GetTilesDAO(getConnection(), board.getId())
                    .access().getOutputParam();

            // Set attributes for the JSP
            req.setAttribute("match", match);
            req.setAttribute("board", board);
            req.setAttribute("tiles", tiles);

            // Forward to the game view
            req.getRequestDispatcher(VIEW_GAME_JSP).forward(req, res);

        } catch (SQLException e) {
            LOGGER.error("Database error while loading game state", e);
            res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database error – please retry later.");
        }
    }
}
