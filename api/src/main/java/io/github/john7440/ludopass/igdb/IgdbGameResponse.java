package io.github.john7440.ludopass.igdb;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * A game found in IGDB, not yet in the catalogue
 */
public record IgdbGameResponse(Integer igdbId, String title, LocalDate releaseDate, String imageUrl) {

    private static final String IMAGE_URL = "https://images.igdb.com/igdb/image/upload/t_cover_big/%s.jpg";
    private static final int MAX_TITLE = 200;

    public static IgdbGameResponse from(IgdbGame game) {
        String title = game.name().length() > MAX_TITLE ? game.name().substring(0, MAX_TITLE) : game.name();
        LocalDate releaseDate = game.firstReleaseDate() == null ? null
                : LocalDate.ofInstant(Instant.ofEpochSecond(game.firstReleaseDate()), ZoneOffset.UTC);
        String imageUrl = game.cover() == null ? null : IMAGE_URL.formatted(game.cover().imageId());
        return new IgdbGameResponse(game.id(), title, releaseDate, imageUrl);
    }
}
