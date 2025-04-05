package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.dao.UserLoginDAO;
import it.unipd.dei.webapp.resource.entities.Message;
import it.unipd.dei.webapp.resource.entities.User;
import it.unipd.dei.webapp.util.ErrorCode;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

public class LoginServlet extends AbstractDatabaseServlet {

    private static final String JSON_UTF_8_MEDIA_TYPE = "application/json; charset=utf-8";

    // Per questo backend REST, rispondiamo solo alle POST.
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Message m = new Message("GET method not supported. Use POST for login.");
        response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        m.toJSON(response.getOutputStream());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LogContext.setIPAddress(request.getRemoteAddr());
        LogContext.setResource(request.getRequestURI());
        loginOperations(request, response);
    }

    public void loginOperations(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Message m;
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        session = request.getSession(true);

        String regex_psw = "^(?=.*[A-Z])(?=.*[0-9]).{8,}$";
        String regex_username = "^(?=.*[A-Z]).+$";

        try {
            String username = request.getParameter("username");
            String password = request.getParameter("password");

            if (username == null || username.isEmpty() || !username.matches(regex_username)) {
                m = new Message("Insert a valid username", "E200", "Missing or invalid username");
                response.setStatus(ErrorCode.WRONG_CREDENTIALS.getHTTPCode());
                m.toJSON(response.getOutputStream());
                return;
            } else if (password == null || password.isEmpty() || !password.matches(regex_psw)) {
                m = new Message("Insert a valid password", "E200", "Missing or invalid password");
                response.setStatus(ErrorCode.WRONG_CREDENTIALS.getHTTPCode());
                m.toJSON(response.getOutputStream());
                return;
            } else {
                User user = new User(null, username, password);
                user = new UserLoginDAO(getConnection(), user).access().getOutputParam();
                if (user == null) {
                    m = new Message("The user does not exist", "E200", "User not found");
                    response.setStatus(ErrorCode.USER_NOT_FOUND.getHTTPCode());
                    m.toJSON(response.getOutputStream());
                    return;
                } else {
                    session.setAttribute("user", user);
                    m = new Message("Login successful");
                    response.setStatus(HttpServletResponse.SC_OK);
                    m.toJSON(response.getOutputStream());
                    return;
                }
            }
        } catch (SQLException e) {
            m = new Message("An error occurred SQL", "E200", e.getMessage());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(response.getOutputStream());
        } catch (NumberFormatException e) {
            m = new Message("An error occurred handling numbers", "E200", e.getMessage());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(response.getOutputStream());
        }
    }
}
