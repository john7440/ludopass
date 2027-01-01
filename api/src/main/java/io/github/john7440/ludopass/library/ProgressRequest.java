package io.github.john7440.ludopass.library;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Where the player is in a game: the rating and the hours can stay empty
 */
public record ProgressRequest(
        @NotNull(message = "Le statut est obligatoire")
        Status status,

        @Min(value = 1, message = "La note doit être entre 1 et 10")
        @Max(value = 10, message = "La note doit être entre 1 et 10")
        Integer rating,

        @Min(value = 0, message = "Le temps de jeu doit être entre 0 et 99999 heures")
        @Max(value = 99999, message = "Le temps de jeu doit être entre 0 et 99999 heures")
        Integer hoursPlayed) {
}