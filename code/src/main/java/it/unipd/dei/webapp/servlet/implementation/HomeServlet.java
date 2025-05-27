package it.unipd.dei.webapp.servlet.implementation;

import it.unipd.dei.webapp.bean.MatchHistoryPage;
import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


import it.unipd.dei.webapp.dao.implementation.GetMatchesDAO;
import it.unipd.dei.webapp.resource.entities.Match;
import it.unipd.dei.webapp.resource.entities.ResourceList;
import it.unipd.dei.webapp.resource.entities.User;
import jakarta.servlet.http.HttpSession;

import java.sql.SQLException;
import java.util.List;

/**
 * Servlet for handling the home page, including match history for logged-in users.
 */
public class HomeServlet extends AbstractDatabaseServlet {
    private static final String VIEW_HOME = "/WEB-INF/views/home.jsp";

    // Default pagination values
    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 50;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);

        if (session != null && session.getAttribute("user") != null) {
            try {
                loadMatchHistory(req, session);
            } catch (SQLException e) {
                LOGGER.error("Error loading match history", e);
            }
        }

        req.getRequestDispatcher(VIEW_HOME).forward(req, res);
    }


    private void loadMatchHistory(HttpServletRequest req, HttpSession session)
            throws SQLException {

        User user = (User) session.getAttribute("user");

        int page  = parsePositiveInt(req.getParameter("pageNumber"), DEFAULT_PAGE);
        int size  = parsePositiveInt(req.getParameter("pageSize"),  DEFAULT_PAGE_SIZE);
        size = Math.min(size, MAX_PAGE_SIZE);

        // Ask for one extra row to know if a “next” page exists.
        List<Match> tmp = new GetMatchesDAO(getConnection(), user.id(), page, size + 1)
                .access().getOutputParam();          // uses MatchTable.SELECT_PAGINATED_MATCHES :contentReference[oaicite:1]{index=1}

        boolean hasNext = tmp.size() > size;
        if (hasNext) tmp.remove(size);      // keep only ‘size’ records

        MatchHistoryPage historyPage = new MatchHistoryPage(
                tmp,
                page,
                size,
                page > 1,
                hasNext);

        req.setAttribute("historyPage", historyPage);
    }

    private int parsePositiveInt(String raw, int fallback) {
        try {
            int v = Integer.parseInt(raw);
            return v > 0 ? v : fallback;
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}