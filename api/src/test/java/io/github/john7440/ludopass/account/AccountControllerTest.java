package io.github.john7440.ludopass.account;

import io.github.john7440.ludopass.TestDatabaseConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

/**
 * Checks the accounts from the HTTP request to the database
 */
@SpringBootTest
@Import(TestDatabaseConfiguration.class)
@AutoConfigureMockMvc
class AccountControllerTest {

    private static final String PASSWORD = "une-phrase-assez-longue";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository appUserRepository;

    @AfterEach
    void deleteUsers() {
        appUserRepository.deleteAllInBatch();
    }

    //-----------------------------------------------------------
    @Test
    @DisplayName("register - saves the hash, never the password")
    void register_ShouldHashPassword() throws Exception {
        register("jonathan", PASSWORD).andExpect(status().isCreated()).andExpect(jsonPath("$.username").value("jonathan"));

        String hash = appUserRepository.findByUsernameIgnoreCase("jonathan").orElseThrow().getPasswordHash();
        assertThat(hash).startsWith("$2").doesNotContain(PASSWORD);
    }

    //----------------------------------------------------------------------------------
    @Test
    @DisplayName("register - refuses a password under 12 characters or over 72 bytes")
    void register_ShouldLimitPassword() throws Exception {
        register("jonathan", "a".repeat(11)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.password").exists());
        register("jonathan", "é".repeat(37)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.password").exists());
        register("jonathan", "é".repeat(36)).andExpect(status().isCreated());
    }

    //--------------------------------------------------------------------------
    @Test
    @DisplayName("register - refuses a name already taken, whatever the case")
    void register_ShouldRefuseTakenName() throws Exception {
        register("jonathan", PASSWORD).andExpect(status().isCreated());

        register("Jonathan", PASSWORD).andExpect(status().isConflict()).andExpect(jsonPath("$.errors.username").exists());
    }

    //------------------------------------------------------------------
    @Test
    @DisplayName("login then logout - opens and closes the session")
    void login_ShouldOpenSessionUntilLogout() throws Exception {
        register("jonathan", PASSWORD);

        MockHttpSession session = (MockHttpSession) login("jonathan", PASSWORD).andExpect(status().isNoContent()).andReturn().getRequest().getSession(false);
        mockMvc.perform(get("/api/me").session(session)).andExpect(status().isOk()).andExpect(jsonPath("$.username").value("jonathan"));
        mockMvc.perform(post("/api/logout").session(session).with(csrf())).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/me").session(session)).andExpect(status().isUnauthorized());
    }

    //-------------------------------------------------------------------------------------
    @Test
    @DisplayName("login - gives the same answer for a wrong password and an unknown name")
    void login_ShouldRefuseWrongCredentials() throws Exception {
        register("jonathan", PASSWORD);

        login("jonathan", "un-autre-mot-de-passe").andExpect(status().isUnauthorized());
        login("inconnu", PASSWORD).andExpect(status().isUnauthorized());
    }

    //-------------------------------------------------------------------------------------
    @Test
    @DisplayName("login - blocks after five failures, even with the right password or an unknown name")
    void login_ShouldBlockAfterFiveFailures() throws Exception {
        register("cookie", PASSWORD);

        for (String username : List.of("cookie", "personne")) {
            failFiveTimes(username);
            login(username, PASSWORD).andExpect(status().isTooManyRequests());
        }
    }

    //-------------------------------------------------------------------------------------
    @Test
    @DisplayName("login - starts to count again after a success")
    void login_ShouldCountAgainAfterSuccess() throws Exception {
        register("lou", PASSWORD);
        login("lou", "un-autre-mot-de-passe").andExpect(status().isUnauthorized());
        login("lou", PASSWORD).andExpect(status().isNoContent());

        failFiveTimes("lou");
    }

    //-------------------------------------------------------------------------------------
    @Test
    @DisplayName("register - forgets the failures made before the account existed")
    void register_ShouldForgetFailures() throws Exception {
        failFiveTimes("carole");
        register("carole", PASSWORD).andExpect(status().isCreated());

        login("carole", PASSWORD).andExpect(status().isNoContent());
    }

    //--------------------------------------------------------
    @Test
    @DisplayName("anonymous - cannot read the games")
    void anonymous_ShouldBeUnauthorized() throws Exception {
        mockMvc.perform(get("/api/games")).andExpect(status().isUnauthorized());
    }

    //--------------------------------------------------------
    @Test
    @DisplayName("csrf - refuses a request without its token")
    void withoutCsrfToken_ShouldBeForbidden() throws Exception {
        mockMvc.perform(post("/api/login").param("username", "jonathan").param("password", PASSWORD))
                .andExpect(status().isForbidden());
    }

    //--------------------------helpers---------------------------------------------------
    private ResultActions register(String username, String password) throws Exception {
        return mockMvc.perform(post("/api/accounts").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("""
                {"username": "%s", "password": "%s"}""".formatted(username, password)));
    }

    private ResultActions login(String username, String password) throws Exception {
        return mockMvc.perform(post("/api/login").with(csrf()).param("username", username).param("password", password));
    }

    private void failFiveTimes(String username) throws Exception {
        for (int i = 0; i < 5; i++) {
            login(username, "un-autre-mot-de-passe").andExpect(status().isUnauthorized());
        }
    }
}