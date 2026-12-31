package io.github.john7440.ludopass.library;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Every query takes the name of the player, so nobody can reach the library of someone else
 */
public interface LibraryEntryRepository extends JpaRepository<LibraryEntry, Long> {

    // Loads the games in the same query, not one by one
    @EntityGraph(attributePaths = "game")
    Page<LibraryEntry> findByUserUsername(String username, Pageable pageable);

    Optional<LibraryEntry> findByIdAndUserUsername(Long id, String username);
}