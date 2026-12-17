package com.example.operion.identity.application;

import com.example.operion.identity.domain.User;
import com.example.operion.identity.infrastructure.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class AccountService {
    private static final Pattern EMAIL = Pattern.compile(
            "^[^\\s@.]+(?:\\.[^\\s@.]+)*@[a-z0-9](?:[a-z0-9-]*[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]*[a-z0-9])?)+$");
    private final UserRepository users;
    private final PasswordEncoder passwords;

    public AccountService(UserRepository users, PasswordEncoder passwords) {
        this.users = users;
        this.passwords = passwords;
    }

    @Transactional
    public String register(String firstName, String lastName, String email, String password) {
        String address = email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
        if (invalidName(firstName) || invalidName(lastName)
                || address.length() > 150 || !EMAIL.matcher(address).matches()
                || password == null || password.length() < 12 || password.length() > 128 || password.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if (users.findByEmailIgnoreCase(address).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        users.saveAndFlush(new User(firstName.strip(), lastName.strip(), address,
                passwords.encode(password)));
        return address;
    }

    private boolean invalidName(String name) {
        return name == null || name.isBlank() || name.length() > 100;
    }

    @Transactional(readOnly = true)
    public User currentUser(String email) {
        return users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}
