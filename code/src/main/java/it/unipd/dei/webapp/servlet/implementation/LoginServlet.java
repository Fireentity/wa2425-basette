package it.unipd.dei.webapp.servlet.implementation;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * LoginServlet si occupa di gestire le richieste di login.
 * Riceve username e password dal form di login e tenta di autenticarli
 * tramite il DAO UserLoginDAO. In caso di successo, l’utente viene salvato in sessione;
 * in caso di credenziali errate, viene restituito un messaggio di errore al client.
 */
public class LoginServlet extends AbstractDatabaseServlet {

    private static final String VIEW_LOGIN = "/WEB-INF/views/login.jsp";

    @Override protected void doGet(HttpServletRequest req,
                                   HttpServletResponse res)
            throws ServletException, IOException {
        req.getRequestDispatcher(VIEW_LOGIN).forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
    }
}
