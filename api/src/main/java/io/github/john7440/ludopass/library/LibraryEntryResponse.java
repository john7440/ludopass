package io.github.john7440.ludopass.library;

import io.github.john7440.ludopass.game.GameResponse;

import java.time.LocalDate;

public record LibraryEntryResponse(Long id, GameResponse game, Platform platform, Status status,
            Integer rating, Integer hoursPlayed, LocalDate finishedOn) {

    static LibraryEntryResponse from(LibraryEntry entry) {
        return new LibraryEntryResponse(entry.getId(), GameResponse.from(entry.getGame()), entry.getPlatform(),
                entry.getStatus(), entry.getRating(), entry.getHoursPlayed(), entry.getFinishedOn());
    }
}