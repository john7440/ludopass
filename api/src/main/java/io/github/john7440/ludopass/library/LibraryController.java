package io.github.john7440.ludopass.library;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

/**
 * The library of the signed-in player: the name comes from the session, never from the request
 */
@RestController
@RequestMapping("/api/library")
public class LibraryController {

    private final LibraryService libraryService;

    public LibraryController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping
    public PagedModel<LibraryEntryResponse> findAll(Principal principal, @RequestParam(required = false) Status status,
          @RequestParam(required = false) Platform platform, @RequestParam(required = false) @Size(max = 200) String title,
          @RequestParam(defaultValue = "TITLE") LibrarySort sort, @RequestParam(defaultValue = "0") @Min(0) int page,
           @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        LibraryFilter filter = new LibraryFilter(status, platform, title);
        return new PagedModel<>(libraryService.findAll(principal.getName(), filter, sort, page, size));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LibraryEntryResponse add(Principal principal, @Valid @RequestBody LibraryEntryRequest request) {
        return libraryService.add(principal.getName(), request);
    }

    @PutMapping("/{id}/progress")
    public LibraryEntryResponse updateProgress(Principal principal, @PathVariable Long id, @Valid @RequestBody ProgressRequest request) {
        return libraryService.updateProgress(principal.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(Principal principal, @PathVariable Long id) {
        libraryService.remove(principal.getName(), id);
    }
}