package io.github.john7440.ludopass.library;

import io.github.john7440.ludopass.account.AppUser;
import io.github.john7440.ludopass.game.Game;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/**
 * A game in the library of one player, on one platform
 */
@Entity
public class LibraryEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Game game;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Platform platform;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    protected LibraryEntry() {
    }

    public LibraryEntry(AppUser user, Game game, Platform platform, Status status) {
        this.user = user;
        this.game = game;
        this.platform = platform;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Game getGame() {
        return game;
    }

    public Platform getPlatform() {
        return platform;
    }

    public Status getStatus() {
        return status;
    }
}