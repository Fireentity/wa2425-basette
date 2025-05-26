package it.unipd.dei.webapp.servlet.implementation;

import it.unipd.dei.webapp.dao.implementation.GetBoardDAO;
import it.unipd.dei.webapp.dao.implementation.GetLastUnfinishedMatch;
import it.unipd.dei.webapp.dao.implementation.GetMatchDAO;
import it.unipd.dei.webapp.dao.implementation.GetTilesDAO;
import it.unipd.dei.webapp.dao.tables.MatchTable;
import it.unipd.dei.webapp.resource.config.BoardConfig;
import it.unipd.dei.webapp.resource.config.BoardMapConfig;
import it.unipd.dei.webapp.resource.entities.Board;
import it.unipd.dei.webapp.resource.entities.Match;
import it.unipd.dei.webapp.resource.entities.Tile;
import it.unipd.dei.webapp.resource.entities.User;
import it.unipd.dei.webapp.rest.resources.ParsedRoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePatternBuilder;
import it.unipd.dei.webapp.servlet.AbstractConfigDatabaseServlet;
import it.unipd.dei.webapp.util.ResponseUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public final class GameResultsServlet extends AbstractConfigDatabaseServlet {

    private static final RoutePattern URL_PATTERN = RoutePatternBuilder.create()
            .fixed("game")
            .fixed("results")
            .uriParamInt("matchId")
            .build();
    private static final Logger LOGGER = LogManager.getLogger(GameResultsServlet.class);
    private static final String VIEW_GAME_JSP = "/WEB-INF/views/game-results.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (session.getAttribute("user") == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        try {
            URL_PATTERN.checkedParse(req.getRequestURI(),
                    req,
                    (parsed) -> process(parsed, res),
                    (error) -> onError(error, res));
        } catch (Exception e) {
            ResponseUtil.sendInternalServerError(//TODO later change the errors here
                    "Unable to load results match page",
                    "ED11",
                    "Error while executing request, please contact the system administrator to report this error.",
                    e,
                    LOGGER,
                    res);
        }
    }

    private void onError(String error, HttpServletResponse response) {
        ResponseUtil.sendBadRequest(
                error,
                "EA12",
                "error.",
                LOGGER,
                response);
    }

    private void process(ParsedRoutePattern parsedRoutePattern, HttpServletResponse res) throws ServletException, IOException, SQLException {
        HttpServletRequest req = parsedRoutePattern.getReq();
        int matchId = parsedRoutePattern.getIntUriParam("matchId");
        Match match = new GetMatchDAO(getConnection(), matchId).access().getOutputParam();
        Board board = new GetBoardDAO(getConnection(), match.getBoardId()).access().getOutputParam();
        List<Tile> tiles = new GetTilesDAO(getConnection(), board.getId()).access().getOutputParam();

        // Set attributes for the JSP
        req.setAttribute("match", match);
        req.setAttribute("board", board);
        req.setAttribute("tiles", tiles);

        req.getRequestDispatcher(VIEW_GAME_JSP).forward(req, res);
    }
}
