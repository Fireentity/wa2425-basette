package it.unipd.dei.webapp.rest.resources.implementation;

import it.unipd.dei.webapp.dao.implementation.InsertUserDAO;
import it.unipd.dei.webapp.dao.tables.UserTable;
import it.unipd.dei.webapp.resource.entities.Message;
import it.unipd.dei.webapp.resource.requests.RegisterRequest;
import it.unipd.dei.webapp.rest.resources.AbstractRR;
import it.unipd.dei.webapp.util.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;

public final class RegisterRR extends AbstractRR {
    private static final String REGEX_PSW = "^(?=.*[A-Z])(?=.*[0-9]).{8,}$";
    private static final String REGEX_USERNAME = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

    public RegisterRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super("REGISTER", req, res, con);
    }

    @Override
    protected void doServe() throws IOException {
        try {
            // Parse the JSON input to extract the registration information.
            RegisterRequest registerRequest = RegisterRequest.fromJSON(req.getInputStream());
            String email = registerRequest.getEmail();
            String password = registerRequest.getPassword();

            // Check that both email and password are provided.
            if (email == null || email.isEmpty() || !email.matches(REGEX_USERNAME)) {
                ErrorCode.WRONG_CREDENTIALS.sendError(LOGGER, res);
                return;
            }
            if (password == null || password.isEmpty() || !password.matches(REGEX_PSW)) {

                ErrorCode.WRONG_CREDENTIALS.sendError(LOGGER, res);
                return;
            }

            // Create a new user using the InsertUserDAO.
            new InsertUserDAO(con, password, email, new UserTable()).access();

            Message m = new Message("User registered successfully.");
            res.setStatus(HttpServletResponse.SC_OK);
            m.toJSON(res.getOutputStream());
        } catch (Exception e) {
            ErrorCode.UNEXPECTED_REGISTRATION_ERROR.sendError(LOGGER, res, e);
        }
    }
}
