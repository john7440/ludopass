package io.github.john7440.ludopass.game;

public class GameNotFoundException extends RuntimeException {

    public GameNotFoundException(Long id) {
        super("Aucun jeu avec l'identifiant " + id);
    }
}