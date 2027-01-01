package io.github.john7440.ludopass.library;

import org.springframework.data.domain.Sort;

/**
 * The only sorts a client can ask for: the name of a column never comes from the request
 */
public enum LibrarySort {
    TITLE, RATING, ADDED;

    Sort toSort() {
        // The id makes the order stable when everything else is the same
        Sort byTitle = Sort.by(Sort.Order.by("game.title").ignoreCase(), Sort.Order.by("id"));
        return switch (this) {
            case TITLE -> byTitle;
            case RATING -> Sort.by(Sort.Order.desc("rating").nullsLast()).and(byTitle);
            case ADDED -> Sort.by(Sort.Order.desc("addedAt")).and(byTitle);
        };
    }
}