package it.unipd.dei.webapp.servlet.implementation;

import it.unipd.dei.webapp.dao.implementation.GetBoardDAO;
import it.unipd.dei.webapp.dao.implementation.GetLastUnfinishedMatch;
import it.unipd.dei.webapp.dao.implementation.GetTilesDAO;
import it.unipd.dei.webapp.resource.config.BoardConfig;
import it.unipd.dei.webapp.resource.config.BoardMapConfig;
import it.unipd.dei.webapp.resource.config.TileConfig;
import it.unipd.dei.webapp.resource.entities.Board;
import it.unipd.dei.webapp.resource.entities.Match;
import it.unipd.dei.webapp.resource.entities.Tile;
import it.unipd.dei.webapp.resource.entities.User;
import it.unipd.dei.webapp.servlet.AbstractConfigDatabaseServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class GameServlet extends AbstractConfigDatabaseServlet {

    private BoardMapConfig boardConfig;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        try {
            this.boardConfig = loadConfig(BoardMapConfig::fromJSON, "boards.json");
        } catch (IOException e) {
            throw new ServletException("Unable to load config file", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if(session == null) {
            response.sendRedirect("/simple-servlet-1.00/html/login.html");
            return;
        }
        User user = (User) session.getAttribute("user");

        try {
            Match match = new GetLastUnfinishedMatch(getConnection(), user.id()).access().getOutputParam();

            if (match == null) {
                BoardConfig board = boardConfig.getFirstBoard().orElseThrow();
                List<TileConfig> tiles = board.getTiles();

                request.setAttribute("match", null);
                request.setAttribute("board", board);
                request.setAttribute("tiles", tiles);
            } else {
                Board board = new GetBoardDAO(getConnection(), match.getBoardId()).access().getOutputParam();
                List<Tile> tiles = new GetTilesDAO(getConnection(), board.getId()).access().getOutputParam();

                request.setAttribute("match", match);
                request.setAttribute("board", board);
                request.setAttribute("tiles", tiles);
            }

            request.getRequestDispatcher("/jsp/game.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}