package io.github.john7440.ludopass.game;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * What the client sends to create or replace a game, with the same limits as the database
 */
public record GameRequest(
        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 200, message = "Le titre ne doit pas dépasser 200 caractères")
        String title,

        LocalDate releaseDate,

        @Size(max = 500, message = "L'adresse de l'image ne doit pas dépasser 500 caractères")
        @Pattern(regexp = "https?://\\S+", message = "L'adresse de l'image doit commencer par http:// ou https://")
        String imageUrl) {
}