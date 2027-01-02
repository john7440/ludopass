package io.github.john7440.ludopass.dashboard;

import io.github.john7440.ludopass.TestDatabaseConfiguration;
import io.github.john7440.ludopass.account.AppUser;
import io.github.john7440.ludopass.account.AppUserRepository;
import io.github.john7440.ludopass.game.Game;
import io.github.john7440.ludopass.game.GameRepository;
import io.github.john7440.ludopass.library.LibraryEntry;
import io.github.john7440.ludopass.library.LibraryEntryRepository;
import io.github.john7440.ludopass.library.Platform;
import io.github.john7440.ludopass.library.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import(TestDatabaseConfiguration.class)
@AutoConfigureMockMvc
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LibraryEntryRepository libraryEntryRepository;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    private AppUser john;
    private AppUser lou;
    private final LocalDate today = LocalDate.now();

    @BeforeEach
    void createPlayers() {
        john = appUserRepository.save(new AppUser("john", "unused"));
        lou = appUserRepository.save(new AppUser("lou", "unused"));
    }

    @AfterEach
    void deleteEverything() {
        libraryEntryRepository.deleteAllInBatch();
        gameRepository.deleteAllInBatch();
        appUserRepository.deleteAllInBatch();
    }

    @Test
    @DisplayName("GET - counts the games of the player, never those of someone else")
    void getDashboard_ShouldCountOwnGames() throws Exception {
        add(john, Status.PLAYING, 8, 10, today);
        add(john, Status.FINISHED, 9, 30, today);
        add(john, Status.WISHLIST, null, null, today);
        add(lou, Status.FINISHED, 1, 500, today);

        mockMvc.perform(get("/api/dashboard").with(user("john")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.byStatus.PLAYING").value(1))
                .andExpect(jsonPath("$.byStatus.FINISHED").value(1))
                .andExpect(jsonPath("$.byStatus.WISHLIST").value(1))
                .andExpect(jsonPath("$.byStatus.DROPPED").value(0))
                .andExpect(jsonPath("$.hoursPlayed").value(40))
                .andExpect(jsonPath("$.averageRating").value(8.5))
                .andExpect(jsonPath("$.finishedByMonth[11].count").value(1));
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("GET - gives the last twelve months, even the empty ones")
    void getDashboard_ShouldGiveTwelveMonths() throws Exception {
        add(john, Status.FINISHED, null, null, today.minusMonths(11));
        add(john, Status.FINISHED, null, null, today.minusMonths(11));
        add(john, Status.FINISHED, null, null, today.minusMonths(12));

        mockMvc.perform(get("/api/dashboard").with(user("john")))
                .andExpect(jsonPath("$.finishedByMonth.length()").value(12))
                .andExpect(jsonPath("$.finishedByMonth[0].month").value(YearMonth.from(today).minusMonths(11).toString()))
                .andExpect(jsonPath("$.finishedByMonth[0].count").value(2))
                .andExpect(jsonPath("$.finishedByMonth[11].month").value(YearMonth.from(today).toString()))
                .andExpect(jsonPath("$.finishedByMonth[11].count").value(0));
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("GET - answers zeros for an empty library, 401 without a session")
    void getDashboard_ShouldAcceptEmptyLibrary() throws Exception {
        mockMvc.perform(get("/api/dashboard").with(user("john")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.byStatus.length()").value(5))
                .andExpect(jsonPath("$.hoursPlayed").value(0))
                .andExpect(jsonPath("$.averageRating").isEmpty());
        mockMvc.perform(get("/api/dashboard")).andExpect(status().isUnauthorized());
    }

    //--------------------------helpers--------------------------------------------------------------------------
    private void add(AppUser player, Status status, Integer rating, Integer hours, LocalDate day) {
        Game game = gameRepository.save(new Game("Celeste", null, null));
        LibraryEntry entry = new LibraryEntry(player, game, Platform.PC, Status.TO_PLAY);
        entry.updateProgress(status, rating, hours, day);
        libraryEntryRepository.save(entry);
    }
}
