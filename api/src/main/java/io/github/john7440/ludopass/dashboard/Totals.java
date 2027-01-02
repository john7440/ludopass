package io.github.john7440.ludopass.dashboard;

/**
 * Both are null when no game has hours or a rating
 */
public record Totals(Long hoursPlayed, Double averageRating) {
}
