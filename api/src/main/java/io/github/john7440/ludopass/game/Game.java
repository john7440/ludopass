package io.github.john7440.ludopass.game;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDate;

/**
 * A video game, typed by hand or copied from RAWG
 */
@Entity
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    private LocalDate releaseDate;

    @Column(length = 500)
    private String imageUrl;

    @Column(unique = true)
    private Integer rawgId;
}