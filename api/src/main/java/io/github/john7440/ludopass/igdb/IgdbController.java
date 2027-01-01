package io.github.john7440.ludopass.igdb;

import io.github.john7440.ludopass.game.GameResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/igdb/games")
public class IgdbController {

    private final IgdbService igdbService;

    public IgdbController(IgdbService igdbService) {
        this.igdbService = igdbService;
    }

    @GetMapping
    public List<IgdbGameResponse> search(@RequestParam @NotBlank @Size(max = 100) String title) {
        return igdbService.search(title);
    }

    /**
     * The client only sends the id: the title and the image always come from IGDB
     */
    @PostMapping("/{igdbId}")
    public GameResponse copy(@PathVariable int igdbId) {
        return igdbService.copy(igdbId);
    }
}
