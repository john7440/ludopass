package io.github.john7440.ludopass.game;

import java.time.LocalDate;

/**
 * What the API answers for a game
 */
public record GameResponse(Long id, String title, LocalDate releaseDate, String imageUrl) {

    public static GameResponse from(Game game) {
        return new GameResponse(game.getId(), game.getTitle(), game.getReleaseDate(), game.getImageUrl());
    }
}