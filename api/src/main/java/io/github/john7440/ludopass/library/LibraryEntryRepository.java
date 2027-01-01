package io.github.john7440.ludopass.library;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

/**
 * Every query takes the name of the player, so nobody can reach the library of someone else
 */
public interface LibraryEntryRepository extends JpaRepository<LibraryEntry, Long>, JpaSpecificationExecutor<LibraryEntry> {

    // Loads the games in the same query, not one by one. LibraryFilter.of builds the filter
    @Override
    @EntityGraph(attributePaths = "game")
    Page<LibraryEntry> findAll(Specification<LibraryEntry> filter, Pageable pageable);

    Optional<LibraryEntry> findByIdAndUserUsername(Long id, String username);
}