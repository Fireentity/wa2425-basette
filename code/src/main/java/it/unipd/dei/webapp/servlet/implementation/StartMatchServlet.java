package it.unipd.dei.webapp.servlet.implementation;

import it.unipd.dei.webapp.resource.config.BoardConfig;
import it.unipd.dei.webapp.resource.config.BoardMapConfig;
import it.unipd.dei.webapp.rest.resources.ParsedRoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePattern;
import it.unipd.dei.webapp.rest.resources.RoutePatternBuilder;
import it.unipd.dei.webapp.servlet.AbstractConfigDatabaseServlet;
import it.unipd.dei.webapp.util.ResponseUtil;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Optional;

public final class StartMatchServlet extends AbstractConfigDatabaseServlet {

    private static final RoutePattern URL_PATTERN = RoutePatternBuilder.create()
            .fixed("game")
            .fixed("start")
            .queryParamString("configId")
            .build();

    private static final Logger LOGGER = LogManager.getLogger(StartMatchServlet.class);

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
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse res) throws IOException {
        boardsConfig = loadConfig(BoardMapConfig::fromJSON, "boards.json");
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
            ResponseUtil.sendInternalServerError(
                    "Unable to load start match page",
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
                response);    }

    private void process(ParsedRoutePattern parsedRoutePattern, HttpServletResponse res) throws ServletException, IOException {
        HttpServletRequest req = parsedRoutePattern.getReq();
        String config = parsedRoutePattern.getStringQueryParam("configId");
        String fallbackConfig = boardsConfig.getDefaultBoard();
        Optional<BoardConfig> defaultBoard = boardsConfig.getBoard(fallbackConfig);
        Optional<BoardConfig> chosenBoard = boardsConfig.getBoard(config);

        req.setAttribute("boardsConfig", boardsConfig);

        if(chosenBoard.isPresent()) {
            req.setAttribute("defaultBoard", chosenBoard.orElseThrow());
            req.setAttribute("selectedConfig", config);
        } else {
            req.setAttribute("defaultBoard", defaultBoard.orElseThrow());
            req.setAttribute("selectedConfig", fallbackConfig);
        }

        req.getRequestDispatcher(VIEW_INIT_GAME_JSP).forward(req, res);
    }
}
