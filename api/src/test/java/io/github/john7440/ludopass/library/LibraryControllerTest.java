package io.github.john7440.ludopass.library;

import io.github.john7440.ludopass.TestDatabaseConfiguration;
import io.github.john7440.ludopass.account.AppUser;
import io.github.john7440.ludopass.account.AppUserRepository;
import io.github.john7440.ludopass.game.Game;
import io.github.john7440.ludopass.game.GameRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.contains;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Checks that each player only reaches their own library
 */
@SpringBootTest
@Import(TestDatabaseConfiguration.class)
@AutoConfigureMockMvc
class LibraryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LibraryEntryRepository libraryEntryRepository;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    private Long celeste;
    private Long hades;

    @BeforeEach
    void createPlayersAndGames() {
        appUserRepository.save(new AppUser("john", "unused"));
        appUserRepository.save(new AppUser("lou", "unused"));
        hades = gameRepository.save(new Game("hades", null, null)).getId();
        celeste = gameRepository.save(new Game("Celeste", null, null)).getId();
    }

    @AfterEach
    void deleteEverything() {
        libraryEntryRepository.deleteAllInBatch();
        gameRepository.deleteAllInBatch();
        appUserRepository.deleteAllInBatch();
    }

    @Test
    @DisplayName("GET - answers only the games of the player, sorted by title")
    void findAll_ShouldAnswerOwnGames() throws Exception {
        add("john", hades, "PC", "PLAYING").andExpect(status().isCreated());
        add("john", celeste, "NINTENDO", "FINISHED").andExpect(status().isCreated());
        add("lou", celeste, "PC", "WISHLIST").andExpect(status().isCreated());

        mockMvc.perform(get("/api/library").with(user("john")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].game.title").value("Celeste"))
                .andExpect(jsonPath("$.content[0].platform").value("NINTENDO"))
                .andExpect(jsonPath("$.content[0].status").value("FINISHED"))
                .andExpect(jsonPath("$.content[1].game.title").value("hades"));
    }

    //-------------------------------------------------------------------------------------------
    @Test
    @DisplayName("POST - refuses the same game twice on one platform, accepts another platform")
    void add_ShouldRefuseDuplicate() throws Exception {
        add("john", celeste, "PC", "TO_PLAY").andExpect(status().isCreated());
        add("john", celeste, "PC", "FINISHED").andExpect(status().isConflict()).andExpect(jsonPath("$.errors.platform").exists());
        add("john", celeste, "XBOX", "TO_PLAY").andExpect(status().isCreated());
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("POST - refuses an unknown game, an unknown status and a missing platform")
    void add_ShouldRefuseInvalidRequest() throws Exception {
        add("john", 9999L, "PC", "TO_PLAY").andExpect(status().isNotFound());
        add("john", celeste, "PC", "LOST").andExpect(status().isBadRequest());
        send("john", "{\"gameId\": %d, \"status\": \"TO_PLAY\"}".formatted(celeste))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.platform").exists());
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("DELETE - removes the entry, never the one of someone else")
    void remove_ShouldOnlyReachOwnEntry() throws Exception {
        add("john", celeste, "PC", "TO_PLAY");
        Long id = libraryEntryRepository.findAll().getFirst().getId();

        mockMvc.perform(delete("/api/library/{id}", id).with(user("lou")).with(csrf())).andExpect(status().isNotFound());
        assertThat(libraryEntryRepository.count()).isEqualTo(1);

        mockMvc.perform(delete("/api/library/{id}", id).with(user("john")).with(csrf())).andExpect(status().isNoContent());
        assertThat(libraryEntryRepository.count()).isZero();
        assertThat(gameRepository.count()).isEqualTo(2);
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("PUT - saves the progress and the end date")
    void updateProgress_ShouldSaveProgress() throws Exception {
        add("john", celeste, "PC", "PLAYING");
        Long id = libraryEntryRepository.findAll().getFirst().getId();

        progress("john", id, "FINISHED", "9", "12").andExpect(status().isOk());

        mockMvc.perform(get("/api/library").with(user("john")))
                .andExpect(jsonPath("$.content[0].status").value("FINISHED"))
                .andExpect(jsonPath("$.content[0].rating").value(9))
                .andExpect(jsonPath("$.content[0].hoursPlayed").value(12))
                .andExpect(jsonPath("$.content[0].finishedOn").isNotEmpty());
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("PUT - refuses a rating outside 1 to 10 and negative hours")
    void updateProgress_ShouldRefuseInvalidValues() throws Exception {
        add("john", celeste, "PC", "PLAYING");
        Long id = libraryEntryRepository.findAll().getFirst().getId();

        progress("john", id, "PLAYING", "0", "null").andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.rating").exists());
        progress("john", id, "PLAYING", "11", "null").andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.rating").exists());
        progress("john", id, "PLAYING", "null", "-1").andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.hoursPlayed").exists());
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("PUT - never reaches the entry of someone else")
    void updateProgress_ShouldOnlyReachOwnEntry() throws Exception {
        add("john", celeste, "PC", "PLAYING");
        Long id = libraryEntryRepository.findAll().getFirst().getId();

        progress("lou", id, "DROPPED", "1", "0").andExpect(status().isNotFound());

        assertThat(libraryEntryRepository.findAll().getFirst().getStatus()).isEqualTo(Status.PLAYING);
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("GET - filters by status and platform")
    void findAll_ShouldFilter() throws Exception {
        add("john", celeste, "PC", "PLAYING");
        add("john", celeste, "XBOX", "FINISHED");
        add("john", hades, "PC", "FINISHED");

        search("status", "FINISHED").andExpect(jsonPath("$.page.totalElements").value(2));
        search("status", "FINISHED", "platform", "PC")
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].game.title").value("hades"));
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("GET - finds a title without its accents or capital letters")
    void findAll_ShouldSearchTitle() throws Exception {
        Long pokemon = createGame("Pokémon");
        add("john", pokemon, "NINTENDO", "PLAYING");
        add("lou", pokemon, "NINTENDO", "PLAYING");
        add("john", createGame("100% Orange"), "PC", "PLAYING");
        add("john", createGame("1000 Orange"), "PC", "PLAYING");

        search("title", "POKEMON").andExpect(jsonPath("$.content[0].game.title").value("Pokémon"));
        search("title", "pokémon").andExpect(jsonPath("$.page.totalElements").value(1));
        search("title", "100%").andExpect(jsonPath("$.page.totalElements").value(1));
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("GET - sorts by title, rating or date, never by another field")
    void findAll_ShouldSort() throws Exception {
        add("john", hades, "PC", "FINISHED");
        progress("john", libraryEntryRepository.findAll().getFirst().getId(), "FINISHED", "9", "null");
        add("john", celeste, "PC", "PLAYING");
        add("john", createGame("Élite"), "PC", "PLAYING");

        search("sort", "TITLE").andExpect(jsonPath("$.content[*].game.title").value(contains("Celeste", "Élite", "hades")));
        search("sort", "RATING").andExpect(jsonPath("$.content[*].game.title").value(contains("hades", "Celeste", "Élite")));
        search("sort", "ADDED").andExpect(jsonPath("$.content[*].game.title").value(contains("Élite", "Celeste", "hades")));
        search("sort", "user.passwordHash").andExpect(status().isBadRequest());
    }

    //--------------------------helpers--------------------------------------------------------------------------
    private ResultActions add(String username, Long gameId, String platform, String status) throws Exception {
        return send(username, """
                {"gameId": %d, "platform": "%s", "status": "%s"}""".formatted(gameId, platform, status));
    }

    private Long createGame(String title) {
        return gameRepository.save(new Game(title, null, null)).getId();
    }

    private ResultActions search(String... params) throws Exception {
        MockHttpServletRequestBuilder request = get("/api/library").with(user("john"));
        for (int i = 0; i < params.length; i += 2) {
            request.param(params[i], params[i + 1]);
        }
        return mockMvc.perform(request);
    }

    private ResultActions progress(String username, Long id, String status, String rating, String hours) throws Exception {
        return mockMvc.perform(put("/api/library/{id}/progress", id).with(user(username)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"status": "%s", "rating": %s, "hoursPlayed": %s}""".formatted(status, rating, hours)));
    }

    private ResultActions send(String username, String json) throws Exception {
        return mockMvc.perform(post("/api/library").with(user(username)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json));
    }
}