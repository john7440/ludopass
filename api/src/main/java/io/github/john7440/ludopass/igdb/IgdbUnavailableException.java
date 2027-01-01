package io.github.john7440.ludopass.igdb;

public class IgdbUnavailableException extends RuntimeException {

    public IgdbUnavailableException(String reason) {
        super(reason);
    }
}
