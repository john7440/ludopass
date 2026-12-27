package io.github.john7440.ludopass.game;

import io.github.john7440.ludopass.TestDatabaseConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Checks the rules of the game table, created by Flyway
 */
@SpringBootTest
@Import(TestDatabaseConfiguration.class)
@Transactional
class GameTableTest {

    @Autowired
    private JdbcClient jdbcClient;

    @Test
    @DisplayName("insert - accepts several games without a RAWG id")
    void insert_ShouldAcceptSeveralGamesWithoutRawgId() {
        insert("Celeste", null);
        insert("Hades", null);
        assertThat(jdbcClient.sql("SELECT count(*) FROM game").query(Long.class).single()).isEqualTo(2);
    }

    @Test
    @DisplayName("insert - refuses the same RAWG id twice")
    void insert_ShouldRefuseDuplicateRawgId() {
        insert("Celeste", 1);
        assertThatThrownBy(() -> insert("Celeste", 1)).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("insert - refuses a blank title")
    void insert_ShouldRefuseBlankTitle() {
        assertThatThrownBy(() -> insert("   ", null)).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("insert - refuses a title of more than 200 characters")
    void insert_ShouldRefuseTooLongTitle() {
        String title = "a".repeat(201);
        assertThatThrownBy(() -> insert(title, null)).isInstanceOf(DataIntegrityViolationException.class);
    }

    private void insert(String title, Integer rawgId) {
        jdbcClient.sql("INSERT INTO game (title, rawg_id) VALUES (?, ?)").param(title).param(rawgId).update();
    }
}