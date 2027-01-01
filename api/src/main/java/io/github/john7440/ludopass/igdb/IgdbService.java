package io.github.john7440.ludopass.igdb;

import io.github.john7440.ludopass.game.Game;
import io.github.john7440.ludopass.game.GameNotFoundException;
import io.github.john7440.ludopass.game.GameRepository;
import io.github.john7440.ludopass.game.GameResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * No transaction here: the database does not have to wait for the answer of IGDB
 */
@Service
public class IgdbService {

    private final IgdbClient igdbClient;
    private final GameRepository gameRepository;

    public IgdbService(IgdbClient igdbClient, GameRepository gameRepository) {
        this.igdbClient = igdbClient;
        this.gameRepository = gameRepository;
    }

    @Cacheable(cacheNames = "igdb-search", key = "#title.strip().toLowerCase()")
    public List<IgdbGameResponse> search(String title) {
        return igdbClient.search(title).stream().map(IgdbGameResponse::from).toList();
    }

    /**
     * Copies the game in the catalogue, or answers the copy that is already there
     */
    public GameResponse copy(int igdbId) {
        Game game = gameRepository.findByIgdbId(igdbId).orElseGet(() -> save(igdbId));
        return GameResponse.from(game);
    }

    private Game save(int igdbId) {
        IgdbGameResponse found = igdbClient.findById(igdbId).map(IgdbGameResponse::from)
                .orElseThrow(() -> new GameNotFoundException((long) igdbId));
        try {
            return gameRepository.save(new Game(found.title(), found.releaseDate(), found.imageUrl(), igdbId));
        } catch (DataIntegrityViolationException duplicate) {
            // Another player has just copied the same game
            return gameRepository.findByIgdbId(igdbId).orElseThrow(() -> duplicate);
        }
    }
}
