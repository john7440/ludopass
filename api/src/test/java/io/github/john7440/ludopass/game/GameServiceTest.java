package io.github.john7440.ludopass.game;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameServiceTest {

    @Mock
    private GameRepository gameRepository;

    @InjectMocks
    private GameService gameService;

    //---------------------------------------------------------------
    @Test
    @DisplayName("create - removes the spaces around the title")
    void create_ShouldTrimTitle() {
        when(gameRepository.save(any(Game.class))).thenAnswer(invocation -> invocation.getArgument(0));
        GameResponse game = gameService.create(new GameRequest("  Celeste ", null, null));

        assertThat(game.title()).isEqualTo("Celeste");
    }

    //---------------------------------------------------------------
    @Test
    @DisplayName("update - replaces every field")
    void update_ShouldReplaceEveryField() {
        Game game = new Game("Celeste", LocalDate.of(2018, 1, 25), "https://example.com/celeste.jpg");
        when(gameRepository.findById(1L)).thenReturn(Optional.of(game));
        gameService.update(1L, new GameRequest("Hades", LocalDate.of(2020, 9, 17), null));

        assertThat(game.getTitle()).isEqualTo("Hades");
        assertThat(game.getReleaseDate()).isEqualTo(LocalDate.of(2020, 9, 17));
        assertThat(game.getImageUrl()).isNull();
    }

    //---------------------------------------------------------------
    @Test
    @DisplayName("findById - refuses an unknown game")
    void findById_ShouldRefuseUnknownGame() {
        when(gameRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> gameService.findById(99L)).isInstanceOf(GameNotFoundException.class);
    }

    //---------------------------------------------------------------
    @Test
    @DisplayName("delete - deletes nothing when the game is unknown")
    void delete_ShouldRefuseUnknownGame() {
        when(gameRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> gameService.delete(99L)).isInstanceOf(GameNotFoundException.class);
        verify(gameRepository, never()).delete(any(Game.class));
    }
}