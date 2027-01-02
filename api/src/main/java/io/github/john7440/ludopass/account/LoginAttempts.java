package io.github.john7440.ludopass.account;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Ticker;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Locale;

/**
 * Counts the tries of each name, so that nobody can test passwords one after the other
 */
@Component
public class LoginAttempts {

    private static final int MAX_ATTEMPTS = 5;
    private static final int MAX_NAME_LENGTH = 30;
    private static final Duration BLOCK_TIME = Duration.ofMinutes(15);

    private final Cache<String, Integer> attempts;

    public LoginAttempts() {
        this(Ticker.systemTicker());
    }

    // The tests give their own clock, to avoid waiting 15 minutes
    LoginAttempts(Ticker ticker) {
        this.attempts = Caffeine.newBuilder().ticker(ticker).maximumSize(10_000).expireAfterWrite(BLOCK_TIME).build();
    }

    /**
     * Counts one try, before the password is checked. Answers false when the name is blocked
     */
    public boolean tryAttempt(String username) {
        String key = toKey(username);
        Integer count = attempts.getIfPresent(key);
        if (count != null && count >= MAX_ATTEMPTS) {
            return false;
        }
        return attempts.asMap().merge(key, 1, Integer::sum) <= MAX_ATTEMPTS;
    }

    public void forget(String username) {
        attempts.invalidate(toKey(username));
    }

    /**
     * Same name as for the database, whatever the case. Cut, so that a huge name cannot fill the memory
     */
    private static String toKey(String username) {
        String name = username.trim().toUpperCase(Locale.ROOT);
        return name.substring(0, Math.min(name.length(), MAX_NAME_LENGTH));
    }
}