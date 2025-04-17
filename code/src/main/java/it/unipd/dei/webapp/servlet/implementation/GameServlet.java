package it.unipd.dei.webapp.servlet.implementation;

import it.unipd.dei.webapp.dao.implementation.GetBoardDAO;
import it.unipd.dei.webapp.dao.implementation.GetLastUnfinishedMatch;
import it.unipd.dei.webapp.dao.implementation.GetTilesDAO;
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

    private static final String VIEW_GAME_JSP      = "/jsp/game.jsp";
    private static final String VIEW_INIT_GAME_JSP = "/jsp/start-match.jsp";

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
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse res) throws ServletException, IOException {
        boardsConfig = loadConfig(BoardMapConfig::fromJSON, "boards.json");
        HttpSession session = req.getSession(false);
        if (session == null) {
            res.sendRedirect(req.getContextPath() + "/html/login.html");
            return;
        }
        User user = (User) session.getAttribute("user");

        try {
            Match match = new GetLastUnfinishedMatch(getConnection(), user.id())
                    .access().getOutputParam();

            if (match == null) {
                BoardConfig firstBoard = boardsConfig.getFirstBoard().orElseThrow();

                req.setAttribute("boardsConfig", boardsConfig);
                req.setAttribute("defaultBoard", firstBoard);

                req.getRequestDispatcher(VIEW_INIT_GAME_JSP).forward(req, res);
                return;
            }

            Board board = new GetBoardDAO(getConnection(), match.getBoardId())
                    .access().getOutputParam();
            List<Tile> tiles = new GetTilesDAO(getConnection(), board.getId())
                    .access().getOutputParam();

            req.setAttribute("match",  match);
            req.setAttribute("board",  board);
            req.setAttribute("tiles",  tiles);

            req.getRequestDispatcher(VIEW_GAME_JSP).forward(req, res);

        } catch (SQLException e) {
            LOGGER.error("Database error while loading game state", e);
            res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database error – please retry later.");
        }
    }
}
