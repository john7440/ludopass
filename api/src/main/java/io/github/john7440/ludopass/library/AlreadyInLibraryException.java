package io.github.john7440.ludopass.library;

public class AlreadyInLibraryException extends RuntimeException {

    public AlreadyInLibraryException() {
        super("Ce jeu est déjà dans votre collection sur cette plateforme");
    }
}