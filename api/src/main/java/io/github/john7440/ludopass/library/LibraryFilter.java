package io.github.john7440.ludopass.library;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * What the player looks for in their library: a null field filters nothing
 */
public record LibraryFilter(Status status, Platform platform, String title) {

    /**
     * Always starts with the name of the player, so nobody can reach the library of someone else
     */
    Specification<LibraryEntry> of(String username) {
        return (entry, query, builder) -> {
            List<Predicate> conditions = new ArrayList<>();
            conditions.add(builder.equal(entry.get("user").get("username"), username));
            if (status != null) {
                conditions.add(builder.equal(entry.get("status"), status));
            }
            if (platform != null) {
                conditions.add(builder.equal(entry.get("platform"), platform));
            }
            if (title != null && !title.isBlank()) {
                Expression<String> lowerTitle = builder.lower(entry.get("game").get("title"));
                Expression<String> plainTitle = builder.function("unaccent", String.class, lowerTitle);
                conditions.add(builder.like(plainTitle, toPattern(title), '\\'));
            }
            return builder.and(conditions.toArray(Predicate[]::new));
        };
    }

    /**
     * Removes the accents like unaccent does in the database, and searches % and _ as ordinary characters
     */
    static String toPattern(String text) {
        String plain = Normalizer.normalize(text.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace("œ", "oe")
                .replace("æ", "ae");
        return "%" + plain.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }
}