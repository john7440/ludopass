package io.github.john7440.ludopass.game;

import io.github.john7440.ludopass.TestDatabaseConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

/**
 * Checks the game endpoints from the HTTP request to the database
 */
@SpringBootTest
@WithMockUser
@Import(TestDatabaseConfiguration.class)
@AutoConfigureMockMvc
class GameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GameRepository gameRepository;

    @AfterEach
    void deleteGames() {
        gameRepository.deleteAllInBatch();
    }

    //---------------------------------------------------------------
    @Test
    @DisplayName("POST - creates the game and gives its address")
    void create_ShouldAnswerCreated() throws Exception {
        String location = createGame("Celeste");

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Celeste"))
                .andExpect(jsonPath("$.releaseDate").value("2018-01-25"));
    }

    //---------------------------------------------------------------
    @Test
    @DisplayName("POST - refuses a blank title")
    void create_ShouldRefuseBlankTitle() throws Exception {
        mockMvc.perform(post("/api/games").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json("   ")))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors.title").value("Le titre est obligatoire"));
    }

    //---------------------------------------------------------------
    @Test
    @DisplayName("POST - accepts 200 characters in the title, refuses 201")
    void create_ShouldLimitTitleLength() throws Exception {
        createGame("a".repeat(200));

        mockMvc.perform(post("/api/games").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json("a".repeat(201))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());
    }

    //---------------------------------------------------------------
    @Test
    @DisplayName("GET - answers one page, sorted by title")
    void findAll_ShouldAnswerSortedPage() throws Exception {
        createGame("Zelda");
        createGame("hades");
        createGame("Celeste");

        mockMvc.perform(get("/api/games").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Celeste"))
                .andExpect(jsonPath("$.content[1].title").value("hades"))
                .andExpect(jsonPath("$.page.totalElements").value(3))
                .andExpect(jsonPath("$.page.totalPages").value(2));
    }

    //---------------------------------------------------------------
    @Test
    @DisplayName("GET - refuses a page of more than 100 games")
    void findAll_ShouldLimitPageSize() throws Exception {
        mockMvc.perform(get("/api/games").param("size", "101")).andExpect(status().isBadRequest());
    }

    //---------------------------------------------------------------
    @Test
    @DisplayName("PUT - saves the new values")
    void update_ShouldSaveNewValues() throws Exception {
        String location = createGame("Celeste");

        mockMvc.perform(put(location).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json("Hades"))).andExpect(status().isOk());
        mockMvc.perform(get(location)).andExpect(jsonPath("$.title").value("Hades"));
    }

    //---------------------------------------------------------------
    @Test
    @DisplayName("DELETE - removes the game")
    void delete_ShouldRemoveGame() throws Exception {
        String location = createGame("Celeste");

        mockMvc.perform(delete(location).with(csrf())).andExpect(status().isNoContent());

        mockMvc.perform(get(location)).andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    //---------------------------helpers------------------------------------
    private String createGame(String title) throws Exception {
        return mockMvc.perform(post("/api/games").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json(title)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    private String json(String title) {
        return """
                {"title": "%s", "releaseDate": "2018-01-25"}""".formatted(title);
    }
}