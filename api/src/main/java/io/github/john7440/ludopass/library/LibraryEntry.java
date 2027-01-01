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

import java.time.LocalDate;
import java.time.Instant;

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

    private Integer rating;

    private Integer hoursPlayed;

    private LocalDate finishedOn;

    // Filled by the database, only used to sort
    @Column(insertable = false, updatable = false)
    private Instant addedAt;

    protected LibraryEntry() {
    }

    public LibraryEntry(AppUser user, Game game, Platform platform, Status status) {
        this.user = user;
        this.game = game;
        this.platform = platform;
        this.status = status;
    }

    /**
     * Keeps the date of the day when the game becomes finished, forgets it when the game is no longer finished
     */
    public void updateProgress(Status newStatus, Integer rating, Integer hoursPlayed, LocalDate today) {
        if (newStatus != Status.FINISHED) {
            this.finishedOn = null;
        } else if (this.status != Status.FINISHED) {
            this.finishedOn = today;
        }
        this.status = newStatus;
        this.rating = rating;
        this.hoursPlayed = hoursPlayed;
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


    public Integer getRating() {
        return rating;
    }

    public Integer getHoursPlayed() {
        return hoursPlayed;
    }

    public LocalDate getFinishedOn() {
        return finishedOn;
    }
}