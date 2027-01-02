package io.github.john7440.ludopass.igdb;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A game as IGDB sends it. The date is a number of seconds since 1970
 */
public record IgdbGame(Integer id, String name, @JsonProperty("first_release_date") Long firstReleaseDate,
        Cover cover, @JsonProperty("total_rating_count") Integer votes) {

    // Note : IGDB leaves the field out when nobody has voted
    public IgdbGame {
        votes = votes == null ? 0 : votes;
    }

    public record Cover(@JsonProperty("image_id") String imageId) {
    }
}
