package com.example.operion.identity.api;

import com.example.operion.identity.infrastructure.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder passwords;
    private final String email = UUID.randomUUID() + "@example.org";
    private final String password = UUID.randomUUID().toString();

    private String registration(String value) {
        return """
            {"firstName":" Sam ","lastName":"Taylor","email":"%s","password":"%s"}
            """.formatted(email.toUpperCase(Locale.ROOT), value);
    }

    @Test
    void registerLoginSessionAndLogout() throws Exception {
        mvc.perform(get("/api/auth/session")).andExpect(status().isUnauthorized());
        var session = new MockHttpSession();
        String previousId = session.getId();
        String token = csrfToken(session);

        mvc.perform(post("/api/auth/register").session(session).header("X-CSRF-TOKEN", token)
                .contentType(MediaType.APPLICATION_JSON).content(registration(password)))
                .andExpect(status().isCreated()).andExpect(content().string(""));
        assertNotEquals(previousId, session.getId());
        mvc.perform(get("/api/auth/session").session(session))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value(email));
        mvc.perform(post("/api/auth/logout").session(session).header("X-CSRF-TOKEN", token))
                .andExpect(status().isForbidden());
        logout(session);
        var account = users.findByEmailIgnoreCase(email).orElseThrow();
        assertEquals(email, account.getEmail());
        assertNotEquals(password, account.getPasswordHash());
        assertTrue(passwords.matches(password, account.getPasswordHash()));
        assertNotEquals(passwords.encode(password), account.getPasswordHash());
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(registration(password))).andExpect(status().isConflict());

        session = new MockHttpSession();
        token = csrfToken(session);
        mvc.perform(post("/api/auth/login").session(session).header("X-CSRF-TOKEN", token)
                .contentType(MediaType.APPLICATION_JSON).content(login("incorrect")))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/session").session(session)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").session(session).header("X-CSRF-TOKEN", token)
                .contentType(MediaType.APPLICATION_JSON).content(login(password)))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/session").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Sam"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());
        mvc.perform(get("/users").session(session)).andExpect(status().isForbidden());
        logout(session);
    }

    private String login(String value) {
        return """
            {"email":"%s","password":"%s"}
            """.formatted(email.toUpperCase(Locale.ROOT), value);
    }

    private String csrfToken(MockHttpSession session) throws Exception {
        var response = mvc.perform(get("/api/auth/csrf").session(session)).andExpect(status().isOk())
                .andReturn().getResponse();
        return JsonPath.read(response.getContentAsString(), "$.token");
    }

    private void logout(MockHttpSession session) throws Exception {
        mvc.perform(post("/api/auth/logout").session(session).header("X-CSRF-TOKEN", csrfToken(session)))
                .andExpect(status().isNoContent());
        assertTrue(session.isInvalid());
    }

    @Test
    void formLoginStillWorks() throws Exception {
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(registration(password))).andExpect(status().isCreated());
        mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .content("email=" + email + "&password=" + password)).andExpect(status().isNoContent());
    }

    @Test
    void requireCsrfAndValidateRegistrationOnServer() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(login(password))).andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{}")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(registration(password))).andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(registration("short"))).andExpect(status().isBadRequest());
        assertTrue(users.findByEmailIgnoreCase(email).isEmpty());
    }
}
