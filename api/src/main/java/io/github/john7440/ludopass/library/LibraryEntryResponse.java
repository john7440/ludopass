package io.github.john7440.ludopass.library;

import io.github.john7440.ludopass.game.GameResponse;

public record LibraryEntryResponse(Long id, GameResponse game, Platform platform, Status status) {

    static LibraryEntryResponse from(LibraryEntry entry) {
        return new LibraryEntryResponse(entry.getId(), GameResponse.from(entry.getGame()), entry.getPlatform(), entry.getStatus());
    }
}