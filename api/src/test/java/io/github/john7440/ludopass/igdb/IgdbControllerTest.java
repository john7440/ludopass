package io.github.john7440.ludopass.igdb;

import io.github.john7440.ludopass.TestDatabaseConfiguration;
import io.github.john7440.ludopass.game.GameRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Each test searches another title, because the answers stay in the cache
 */
@SpringBootTest
@WithMockUser
@Import(TestDatabaseConfiguration.class)
@AutoConfigureMockMvc
class IgdbControllerTest {

    private static final IgdbGame CELESTE = new IgdbGame(26226, "Celeste", 1516838400L, new IgdbGame.Cover("co3byy"),null);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GameRepository gameRepository;

    @MockitoBean
    private IgdbClient igdbClient;

    @AfterEach
    void deleteGames() {
        gameRepository.deleteAllInBatch();
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("GET - answers the games of IGDB, and asks only once for the same title")
    void search_ShouldUseCache() throws Exception {
        when(igdbClient.search("celeste")).thenReturn(List.of(CELESTE));

        mockMvc.perform(get("/api/igdb/games").param("title", "celeste"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].igdbId").value(26226))
                .andExpect(jsonPath("$[0].releaseDate").value("2018-01-25"));
        mockMvc.perform(get("/api/igdb/games").param("title", " CELESTE "))
                .andExpect(jsonPath("$[0].title").value("Celeste"));

        verify(igdbClient, times(1)).search("celeste");
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("GET - shows the exact title first, then the games with the most votes")
    void search_ShouldShowKnownGamesFirst() throws Exception {
        when(igdbClient.search("pokemon ryen")).thenReturn(List.of(game("Pokemon Topaz", null),
                game("Pokemon Snap", 256), game("Pokemon Ryen", null), game("Pokemon Red", 612)));

        mockMvc.perform(get("/api/igdb/games").param("title", "pokemon ryen"))
                .andExpect(jsonPath("$[*].title", contains("Pokemon Ryen", "Pokemon Red", "Pokemon Snap", "Pokemon Topaz")));
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("GET - answers 503 when IGDB is down, 400 without a title")
    void search_ShouldReportFailure() throws Exception {
        when(igdbClient.search("hades")).thenThrow(new IgdbUnavailableException("timeout"));

        mockMvc.perform(get("/api/igdb/games").param("title", "hades"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.detail").exists());
        mockMvc.perform(get("/api/igdb/games").param("title", " ")).andExpect(status().isBadRequest());
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("POST - copies the game once, even when it is chosen twice")
    void copy_ShouldSaveOnce() throws Exception {
        when(igdbClient.findById(26226)).thenReturn(Optional.of(CELESTE));

        for (int i = 0; i < 2; i++) {
            mockMvc.perform(post("/api/igdb/games/26226").with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.title").value("Celeste"));
        }

        assertThat(gameRepository.count()).isEqualTo(1);
        verify(igdbClient, times(1)).findById(26226);
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("POST - answers 404 for a game that IGDB does not know")
    void copy_ShouldRefuseUnknownGame() throws Exception {
        when(igdbClient.findById(1)).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/igdb/games/1").with(csrf())).andExpect(status().isNotFound());
    }

    //-----------------helpers--------------------------------
    private static IgdbGame game(String name, Integer votes) {
        return new IgdbGame(1, name, null, null, votes);
    }
}
