package io.github.john7440.ludopass.library;

import io.github.john7440.ludopass.account.AppUser;
import io.github.john7440.ludopass.account.AppUserRepository;
import io.github.john7440.ludopass.game.Game;
import io.github.john7440.ludopass.game.GameNotFoundException;
import io.github.john7440.ludopass.game.GameRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
public class LibraryService {

    private static final Sort BY_TITLE = Sort.by(Sort.Order.by("game.title").ignoreCase(), Sort.Order.by("id"));

    private final LibraryEntryRepository libraryEntryRepository;
    private final GameRepository gameRepository;
    private final AppUserRepository appUserRepository;

    public LibraryService(LibraryEntryRepository libraryEntryRepository, GameRepository gameRepository, AppUserRepository appUserRepository) {
        this.libraryEntryRepository = libraryEntryRepository;
        this.gameRepository = gameRepository;
        this.appUserRepository = appUserRepository;
    }

    public Page<LibraryEntryResponse> findAll(String username, int page, int size) {
        return libraryEntryRepository.findByUserUsername(username, PageRequest.of(page, size, BY_TITLE)).map(LibraryEntryResponse::from);
    }

    /**
     * The database refuses the duplicates, so a double click cannot add the game twice
     */
    @Transactional
    public LibraryEntryResponse add(String username, LibraryEntryRequest request) {
        Game game = gameRepository.findById(request.gameId()).orElseThrow(() -> new GameNotFoundException(request.gameId()));
        AppUser user = appUserRepository.findByUsernameIgnoreCase(username).orElseThrow();
        LibraryEntry entry = new LibraryEntry(user, game, request.platform(), request.status());
        try {
            return LibraryEntryResponse.from(libraryEntryRepository.save(entry));
        } catch (DataIntegrityViolationException exception) {
            throw new AlreadyInLibraryException();
        }
    }

    /**
     * No save needed: Hibernate writes the changes at the end of the transaction
     */
    @Transactional
    public LibraryEntryResponse updateProgress(String username, Long id, ProgressRequest request) {
        LibraryEntry entry = getEntry(username, id);
        entry.updateProgress(request.status(), request.rating(), request.hoursPlayed(), LocalDate.now());
        return LibraryEntryResponse.from(entry);
    }

    @Transactional
    public void remove(String username, Long id) {
        libraryEntryRepository.delete(getEntry(username, id));
    }

    /**
     * Answers "not found" for the entry of someone else, so that its existence stays unknown
     */
    private LibraryEntry getEntry(String username, Long id) {
        return libraryEntryRepository.findByIdAndUserUsername(id, username).orElseThrow(LibraryEntryNotFoundException::new);
    }
}