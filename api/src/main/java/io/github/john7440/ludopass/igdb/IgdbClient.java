package io.github.john7440.ludopass.igdb;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * The only class that talks to IGDB. The secret and the token stay here, never in a URL nor in a log
 */
@Component
public class IgdbClient {

    private static final String TOKEN_URL = "https://id.twitch.tv/oauth2/token";
    private static final String GAMES_URL = "https://api.igdb.com/v4/games";
    private static final String FIELDS = "fields name, first_release_date, cover.image_id, total_rating_count; ";
    // Note: Mods (5) and forks (12) are made by fans
    private static final String OFFICIAL = "where version_parent = null & game_type != (5,12); ";

    // Without UTF-8, the accents of the search would be lost
    private static final MediaType TEXT = new MediaType("text", "plain", StandardCharsets.UTF_8);

    private final RestClient restClient;
    private final String clientId;
    private final String clientSecret;

    private String token;
    private Instant tokenEnd;

    public IgdbClient(RestClient.Builder builder, @Value("${igdb.client-id}") String clientId, @Value("${igdb.client-secret}") String clientSecret) {
        this.restClient = builder.build();
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    public List<IgdbGame> search(String title) {
        // A quote would end the text, and let the player write the rest of the query
        String text = title.replaceAll("[\"\\\\]", " ").strip();
        if (text.isEmpty()) {
            return List.of();
        }
        return ask("search \"" + text + "\"; " + FIELDS + OFFICIAL + "limit 100;");
    }

    public Optional<IgdbGame> findById(int id) {
        return ask(FIELDS + "where id = " + id + ";").stream().findFirst();
    }

    private List<IgdbGame> ask(String query) {
        if (clientId.isBlank() || clientSecret.isBlank()) {
            throw new IgdbUnavailableException("IGDB_CLIENT_ID or IGDB_CLIENT_SECRET is missing in .env");
        }
        try {
            return send(query);
        } catch (HttpClientErrorException.Unauthorized refused) {
            // The token can be cancelled before its end: a new one, then a single new try
            forgetToken();
            return sendAgain(query);
        } catch (RestClientException failure) {
            throw new IgdbUnavailableException(failure.getMessage());
        }
    }

    private List<IgdbGame> sendAgain(String query) {
        try {
            return send(query);
        } catch (RestClientException failure) {
            throw new IgdbUnavailableException(failure.getMessage());
        }
    }

    private List<IgdbGame> send(String query) {
        IgdbGame[] games = restClient.post().uri(GAMES_URL)
                .header("Client-ID", clientId)
                .header("Authorization", "Bearer " + getToken())
                .contentType(TEXT)
                .body(query)
                .retrieve()
                .body(IgdbGame[].class);
        return games == null ? List.of() : List.of(games);
    }

    /**
     * Keeps the token until one minute before its end, about two months later
     */
    private synchronized String getToken() {
        if (token == null || Instant.now().isAfter(tokenEnd)) {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("client_id", clientId);
            form.add("client_secret", clientSecret);
            form.add("grant_type", "client_credentials");
            TokenAnswer answer = restClient.post().uri(TOKEN_URL)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(TokenAnswer.class);
            if (answer == null || answer.accessToken() == null) {
                throw new RestClientException("Twitch has sent no token");
            }
            token = answer.accessToken();
            tokenEnd = Instant.now().plusSeconds(answer.expiresIn() - 60);
        }
        return token;
    }

    private synchronized void forgetToken() {
        token = null;
    }

    record TokenAnswer(@JsonProperty("access_token") String accessToken, @JsonProperty("expires_in") long expiresIn) {
    }
}
