package it.unipd.dei.webapp.rest.resources.implementation;

import it.unipd.dei.webapp.dao.implementation.UserLoginDAO;
import it.unipd.dei.webapp.providers.TableProvider;
import it.unipd.dei.webapp.resource.entities.Message;
import it.unipd.dei.webapp.resource.entities.User;
import it.unipd.dei.webapp.resource.requests.LoginRequest;
import it.unipd.dei.webapp.rest.resources.AbstractRR;
import it.unipd.dei.webapp.util.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;

public final class LoginRR extends AbstractRR {
    private final TableProvider tableProvider;

    public LoginRR(HttpServletRequest req, HttpServletResponse res, Connection con, TableProvider tableProvider) {
        super("LOGIN", req, res, con);
        this.tableProvider = tableProvider;
    }

    @Override
    protected void doServe() throws IOException {
        try {
            // Parse the JSON input to extract the login credentials.
            LoginRequest loginRequest = LoginRequest.fromJSON(req.getInputStream());
            String username = loginRequest.getEmail();
            String password = loginRequest.getPassword();

            // Validate the username and password format.
            if (username == null || username.isEmpty()) {
                ErrorCode.WRONG_CREDENTIALS.sendError(LOGGER, res);
                return;
            }
            if (password == null || password.isEmpty()) {
                ErrorCode.WRONG_CREDENTIALS.sendError(LOGGER, res);
                return;
            }

            // Attempt to authenticate the user.
            User user = new UserLoginDAO(con, tableProvider.getUserTable(), username, password).access().getOutputParam();
            if (user == null) {
                ErrorCode.WRONG_CREDENTIALS.sendError(LOGGER, res);
                return;
            }

            // Optionally, set a session attribute.
            req.getSession(true).setAttribute("user", user);

            Message m = new Message("Login successful");
            res.setStatus(HttpServletResponse.SC_OK);
            m.toJSON(res.getOutputStream());
        } catch (Exception e) {
            ErrorCode.UNEXPECTED_LOGIN_ERROR.sendError(LOGGER, res, e);
        }
    }
}
