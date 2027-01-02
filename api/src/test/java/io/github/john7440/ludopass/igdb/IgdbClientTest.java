package io.github.john7440.ludopass.igdb;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.ResponseActions;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withUnauthorizedRequest;

/**
 * Checks the requests sent to IGDB, with fake answers and no network
 */
class IgdbClientTest {

    private static final String POKEMON = """
            [{"id": 1, "name": "Pokémon", "first_release_date": 825465600, "cover": {"id": 9, "image_id": "co1"}},
             {"id": 2, "name": "Sans image"}]""";

    private MockRestServiceServer igdb;
    private IgdbClient igdbClient;

    @BeforeEach
    void createFakeServer() {
        RestClient.Builder builder = RestClient.builder();
        igdb = MockRestServiceServer.bindTo(builder).build();
        igdbClient = new IgdbClient(builder, "my-id", "my-secret");
    }

    @AfterEach
    void checkEveryRequestWasSent() {
        igdb.verify();
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("search - asks for a token once, then sends it with each search")
    void search_ShouldKeepTheToken() {
        expectToken("token-1");
        expectGames("token-1").andExpect(content().string(containsString("search \"Pokémon\";")))
                .andRespond(withSuccess(POKEMON, MediaType.APPLICATION_JSON));
        expectGames("token-1").andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        assertThat(igdbClient.search("Pokémon")).extracting(IgdbGame::name).containsExactly("Pokémon", "Sans image");
        assertThat(igdbClient.search("zzz")).isEmpty();
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("search - removes the quotes, so nobody can change the query")
    void search_ShouldRemoveQuotes() {
        expectToken("token-1");
        expectGames("token-1").andExpect(content().string(containsString("search \"zelda ; limit 500;\";")))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        igdbClient.search("zelda\"; limit 500;");
    }

    //---------------------------------------------------------
    @Test
    @DisplayName("search - leaves out the mods made by fans")
    void search_ShouldLeaveOutMods() {
        expectToken("token-1");
        expectGames("token-1").andExpect(content().string(containsString("game_type != (5,12)")))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        igdbClient.search("zelda");
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("search - asks for a new token when IGDB refuses the old one")
    void search_ShouldRenewRefusedToken() {
        expectToken("old");
        expectGames("old").andRespond(withUnauthorizedRequest());
        expectToken("new");
        expectGames("new").andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        assertThat(igdbClient.search("zelda")).isEmpty();
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("search - reports a failure without the secret")
    void search_ShouldReportFailure() {
        igdb.expect(requestTo("https://id.twitch.tv/oauth2/token")).andRespond(withServerError());

        assertThatThrownBy(() -> igdbClient.search("zelda")).isInstanceOf(IgdbUnavailableException.class)
                .hasMessageNotContaining("my-secret");
    }

    //-------------------------------------------------------------------------
    @Test
    @DisplayName("response - converts the date and the image, which can be missing")
    void response_ShouldConvertGame() {
        IgdbGameResponse game = IgdbGameResponse.from(new IgdbGame(1, "Pokémon", 825465600L, new IgdbGame.Cover("co1"), null));
        IgdbGameResponse noImage = IgdbGameResponse.from(new IgdbGame(2, "a".repeat(201), null, null,null));

        assertThat(game.releaseDate()).isEqualTo("1996-02-28");
        assertThat(game.imageUrl()).isEqualTo("https://images.igdb.com/igdb/image/upload/t_cover_big/co1.jpg");
        assertThat(noImage.title()).hasSize(200);
        assertThat(noImage.releaseDate()).isNull();
        assertThat(noImage.imageUrl()).isNull();
    }

    //--------------------------helpers--------------------------------------------------------------------------
    private void expectToken(String token) {
        igdb.expect(requestTo("https://id.twitch.tv/oauth2/token"))
                .andExpect(content().formDataContains(Map.of("client_id", "my-id", "client_secret", "my-secret")))
                .andRespond(withSuccess("""
                        {"access_token": "%s", "expires_in": 5000000, "token_type": "bearer"}""".formatted(token), MediaType.APPLICATION_JSON));
    }

    private ResponseActions expectGames(String token) {
        return igdb.expect(requestTo("https://api.igdb.com/v4/games"))
                .andExpect(header("Client-ID", "my-id"))
                .andExpect(header("Authorization", "Bearer " + token));
    }
}
