package io.github.john7440.ludopass.account;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotNull(message = "Le nom est obligatoire")
        @Pattern(regexp = "[A-Za-z0-9_-]{3,30}", message = "Le nom doit avoir de 3 à 30 caractères : lettres sans accent, chiffres, - ou _")
        String username,

        @NotNull(message = "Le mot de passe est obligatoire")
        @Size(min = 12, message = "Le mot de passe doit avoir au moins 12 caractères")
        @MaxBytes(value = 72, message = "Le mot de passe est trop long")
        String password) {
}