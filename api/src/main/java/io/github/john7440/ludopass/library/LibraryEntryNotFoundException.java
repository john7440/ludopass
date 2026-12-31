package io.github.john7440.ludopass.library;

public class LibraryEntryNotFoundException extends RuntimeException {

    public LibraryEntryNotFoundException() {
        super("Ce jeu n'est pas dans votre collection");
    }
}
