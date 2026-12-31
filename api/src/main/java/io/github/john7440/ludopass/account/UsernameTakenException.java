package io.github.john7440.ludopass.account;

public class UsernameTakenException extends RuntimeException {

    public UsernameTakenException() {
        super("Ce nom est déjà pris");
    }
}