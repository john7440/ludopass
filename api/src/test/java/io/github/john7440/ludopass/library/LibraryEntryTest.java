package io.github.john7440.ludopass.library;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class LibraryEntryTest {

    private static final LocalDate FRIDAY = LocalDate.of(2027, 1, 1);
    private static final LocalDate SATURDAY = LocalDate.of(2027, 1, 2);
    private final LibraryEntry entry = new LibraryEntry(null, null, Platform.PC, Status.PLAYING);

    @Test
    @DisplayName("updateProgress - keeps the first end date when a finished game is edited")
    void updateProgress_ShouldKeepFirstEndDate() {
        entry.updateProgress(Status.FINISHED, null, 10, FRIDAY);
        entry.updateProgress(Status.FINISHED, 9, 12, SATURDAY);

        assertThat(entry.getFinishedOn()).isEqualTo(FRIDAY);
        assertThat(entry.getRating()).isEqualTo(9);
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("updateProgress - forgets the end date when the game is played again")
    void updateProgress_ShouldForgetEndDate() {
        entry.updateProgress(Status.FINISHED, 9, 12, FRIDAY);
        entry.updateProgress(Status.PLAYING, 9, 12, SATURDAY);

        assertThat(entry.getFinishedOn()).isNull();
    }

    //------------------------------------------------------------------------------------------
    @Test
    @DisplayName("updateProgress - does not invent a date for a game added as already finished")
    void updateProgress_ShouldNotInventEndDate() {
        LibraryEntry oldGame = new LibraryEntry(null, null, Platform.PC, Status.FINISHED);
        oldGame.updateProgress(Status.FINISHED, 8, null, FRIDAY);

        assertThat(oldGame.getFinishedOn()).isNull();
    }
}