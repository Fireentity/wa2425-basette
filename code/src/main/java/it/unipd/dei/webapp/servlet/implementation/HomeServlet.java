package it.unipd.dei.webapp.servlet.implementation;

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

        // If user is logged in, load their match history
        if (session != null && session.getAttribute("user") != null) {
            loadMatchHistory(req, res, session);
        }

        // Forward to the home page
        req.getRequestDispatcher(VIEW_HOME).forward(req, res);
    }
}