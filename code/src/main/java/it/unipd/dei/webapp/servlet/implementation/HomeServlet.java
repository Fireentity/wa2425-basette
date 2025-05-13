package it.unipd.dei.webapp.servlet.implementation;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class HomeServlet extends AbstractDatabaseServlet {
    private static final String VIEW_HOME = "/WEB-INF/views/home.jsp";

    @Override protected void doGet(HttpServletRequest req,
                                   HttpServletResponse res)
            throws ServletException, IOException {
        // load data, set request attributes, …
        req.getRequestDispatcher(VIEW_HOME).forward(req, res);
    }
}
