package it.unipd.dei.webapp.servlet.implementation;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * LoginServlet si occupa di gestire le richieste di login.
 * Riceve username e password dal form di login e tenta di autenticarli
 * tramite il DAO UserLoginDAO. In caso di successo, l’utente viene salvato in sessione;
 * in caso di credenziali errate, viene restituito un messaggio di errore al client.
 */
public class LoginServlet extends AbstractDatabaseServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
    }
}
