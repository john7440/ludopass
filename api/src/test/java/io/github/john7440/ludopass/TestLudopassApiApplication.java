package io.github.john7440.ludopass;

import io.github.john7440.ludopass.igdb.IgdbClient;
import io.github.john7440.ludopass.igdb.IgdbGame;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

/**
 * Starts the real API for the browser tests, with an empty database that disappears at the end and a fake IGDB
 */
public class TestLudopassApiApplication {

    public static void main(String[] args) {
        SpringApplication.from(LudopassApiApplication::main)
                .with(TestDatabaseConfiguration.class, FakeIgdbConfiguration.class)
                .run(args);
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class FakeIgdbConfiguration {

        @Bean
        @Primary
        IgdbClient fakeIgdbClient() {
            return new FakeIgdbClient();
        }
    }

    /**
     * Knows a single game, and never uses the network
     */
    private static class FakeIgdbClient extends IgdbClient {

        private static final IgdbGame CELESTE = new IgdbGame(26226, "Celeste", 1516838400L, null, null);

        FakeIgdbClient() {
            super(RestClient.builder(), "", "");
        }

        @Override
        public List<IgdbGame> search(String title) {
            return title.equalsIgnoreCase("celeste") ? List.of(CELESTE) : List.of();
        }

        @Override
        public Optional<IgdbGame> findById(int id) {
            return id == CELESTE.id() ? Optional.of(CELESTE) : Optional.empty();
        }
    }
}
