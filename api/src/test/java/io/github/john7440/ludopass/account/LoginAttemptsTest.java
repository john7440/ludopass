package io.github.john7440.ludopass.account;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;

class LoginAttemptsTest {

    private final AtomicLong clock = new AtomicLong();
    private final LoginAttempts loginAttempts = new LoginAttempts(clock::get);

    //---------------------------------------------------------------------------------------------
    @Test
    @DisplayName("tryAttempt - blocks the sixth try, whatever the case, and only for this name")
    void tryAttempt_ShouldBlockSixthTry() {
        useAllTries("jonathan");

        assertThat(loginAttempts.tryAttempt("Jonathan")).isFalse();
        assertThat(loginAttempts.tryAttempt("lou")).isTrue();
    }

    //---------------------------------------------------------------------------------------
    @Test
    @DisplayName("tryAttempt - opens again 15 minutes later, even if someone kept trying")
    void tryAttempt_ShouldOpenAgainAfterBlockTime() {
        useAllTries("jonathan");
        clock.addAndGet(Duration.ofMinutes(14).toNanos());
        assertThat(loginAttempts.tryAttempt("jonathan")).isFalse();
        clock.addAndGet(Duration.ofMinutes(1).toNanos());
        assertThat(loginAttempts.tryAttempt("jonathan")).isTrue();
    }

    //-----------------------helpers--------------
    private void useAllTries(String username) {
        for (int i = 0; i < 5; i++) {
            assertThat(loginAttempts.tryAttempt(username)).isTrue();
        }
    }
}