package com.example.operion.identity.api;

import com.example.operion.identity.application.AccountService;
import com.example.operion.identity.domain.User;
import com.example.operion.shared.security.SessionLogin;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AccountService accounts;
    private final SessionLogin sessions;

    public AuthController(AccountService accounts, SessionLogin sessions) {
        this.accounts = accounts;
        this.sessions = sessions;
    }

    @GetMapping("/csrf")
    CsrfToken csrf(CsrfToken token) {
        return token;
    }

    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    void register(@RequestBody Registration form, HttpServletRequest request, HttpServletResponse response) {
        String email = accounts.register(form.firstName(), form.lastName(), form.email(), form.password());
        sessions.signIn(email, form.password(), request, response);
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void login(@RequestBody Login form, HttpServletRequest request, HttpServletResponse response) {
        sessions.signIn(form.email(), form.password(), request, response);
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void loginForm(@RequestBody MultiValueMap<String, String> form,
                   HttpServletRequest request, HttpServletResponse response) {
        sessions.signIn(form.getFirst("email"), form.getFirst("password"), request, response);
    }

    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    void invalidCredentials() {}

    // Concurrent registrations can reach the unique constraint together.
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    void conflict() {}

    @GetMapping("/session")
    Profile session(Principal principal) {
        User user = accounts.currentUser(principal.getName());
        return new Profile(user.getFirstName(), user.getLastName(), user.getEmail());
    }

    record Registration(String firstName, String lastName, String email,
                        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String password) {
        @Override public String toString() { return "Registration[redacted]"; }
    }

    record Login(String email, @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String password) {
        @Override public String toString() { return "Login[redacted]"; }
    }

    record Profile(String firstName, String lastName, String email) {}
}
