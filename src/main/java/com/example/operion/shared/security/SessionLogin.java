package com.example.operion.shared.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class SessionLogin {
    private final AuthenticationManager authentication;
    private final SessionAuthenticationStrategy sessions;
    private final SecurityContextRepository contexts;

    public SessionLogin(AuthenticationManager authentication, SessionAuthenticationStrategy sessions,
                        SecurityContextRepository contexts) {
        this.authentication = authentication;
        this.sessions = sessions;
        this.contexts = contexts;
    }

    public void signIn(String email, String password, HttpServletRequest request, HttpServletResponse response) {
        if (email == null || email.isBlank() || email.length() > 150
                || password == null || password.isBlank() || password.length() > 128) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var credentials = UsernamePasswordAuthenticationToken.unauthenticated(email.strip(), password);
        var authenticated = authentication.authenticate(credentials);
        // Rotate the pre-login session ID and CSRF token before persisting the principal.
        sessions.onAuthentication(authenticated, request, response);
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authenticated);
        SecurityContextHolder.setContext(context);
        contexts.saveContext(context, request, response);
    }
}
