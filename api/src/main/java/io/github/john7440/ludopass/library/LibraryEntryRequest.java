package io.github.john7440.ludopass.library;

import jakarta.validation.constraints.NotNull;

public record LibraryEntryRequest(
        @NotNull(message = "Le jeu est obligatoire")
        Long gameId,

        @NotNull(message = "La plateforme est obligatoire")
        Platform platform,

        @NotNull(message = "Le statut est obligatoire")
        Status status) {
}