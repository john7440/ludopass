package io.github.john7440.ludopass.library;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LibraryFilterTest {

    @Test
    @DisplayName("toPattern - removes accents and capital letters, keeps % and _ as ordinary characters")
    void toPattern_ShouldPrepareTheSearch() {
        assertThat(LibraryFilter.toPattern(" Pokémon ")).isEqualTo("%pokemon%");
        assertThat(LibraryFilter.toPattern("Cœur")).isEqualTo("%coeur%");
        assertThat(LibraryFilter.toPattern("100%_\\")).isEqualTo("%100\\%\\_\\\\%");
    }
}