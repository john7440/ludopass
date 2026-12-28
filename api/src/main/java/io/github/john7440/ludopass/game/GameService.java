package io.github.john7440.ludopass.game;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GameService {

    // The id makes the order stable when two games have the same title
    private static final Sort BY_TITLE = Sort.by(Sort.Order.by("title").ignoreCase(), Sort.Order.by("id"));

    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public Page<GameResponse> findAll(int page, int size) {
        return gameRepository.findAll(PageRequest.of(page, size, BY_TITLE)).map(GameResponse::from);
    }

    public GameResponse findById(Long id) {
        return GameResponse.from(getGame(id));
    }

    @Transactional
    public GameResponse create(GameRequest request) {
        Game game = new Game(request.title().trim(), request.releaseDate(), request.imageUrl());
        return GameResponse.from(gameRepository.save(game));
    }

    /**
     * No save needed: Hibernate writes the changes at the end of the transaction
     */
    @Transactional
    public GameResponse update(Long id, GameRequest request) {
        Game game = getGame(id);
        game.update(request.title().trim(), request.releaseDate(), request.imageUrl());
        return GameResponse.from(game);
    }

    @Transactional
    public void delete(Long id) {
        gameRepository.delete(getGame(id));
    }

    private Game getGame(Long id) {
        return gameRepository.findById(id).orElseThrow(() -> new GameNotFoundException(id));
    }
}