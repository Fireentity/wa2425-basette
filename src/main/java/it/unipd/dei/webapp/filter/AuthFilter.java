package it.unipd.dei.webapp.filter;

import it.unipd.dei.webapp.servlet.LogContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class AuthFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest request,
                            HttpServletResponse response,
                            FilterChain chain) throws IOException, ServletException {
        LogContext.setIPAddress(request.getRemoteAddr());
        HttpSession session = request.getSession(false);
        if(session == null) {
            response.sendRedirect("/login");
            return;
        }
        LogContext.removeIPAddress();
        chain.doFilter(request, response);
    }
}
