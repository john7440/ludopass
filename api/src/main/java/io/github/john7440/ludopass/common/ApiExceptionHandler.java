package io.github.john7440.ludopass.common;

import io.github.john7440.ludopass.game.GameNotFoundException;
import io.github.john7440.ludopass.account.UsernameTakenException;
import io.github.john7440.ludopass.library.AlreadyInLibraryException;
import io.github.john7440.ludopass.library.LibraryEntryNotFoundException;
import io.github.john7440.ludopass.igdb.IgdbUnavailableException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Answers every error in the application/problem+json format
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler({GameNotFoundException.class, LibraryEntryNotFoundException.class})
    public ProblemDetail handleNotFound(RuntimeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    //---------------------------------------------------
    @ExceptionHandler(AlreadyInLibraryException.class)
    public ProblemDetail handleAlreadyInLibrary(AlreadyInLibraryException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
        problem.setProperty("errors", Map.of("platform", exception.getMessage()));
        return problem;
    }

    //-----------------------------------------------
    @ExceptionHandler(UsernameTakenException.class)
    public ProblemDetail handleUsernameTaken(UsernameTakenException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
        problem.setProperty("errors", Map.of("username", exception.getMessage()));
        return problem;
    }

    //-----------------------------------------------
    @ExceptionHandler(IgdbUnavailableException.class)
    public ProblemDetail handleIgdbUnavailable(IgdbUnavailableException exception) {
        // The reason is for the log, not for the player
        logger.warn("IGDB is unavailable: " + exception.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "IGDB ne répond pas, le jeu peut être ajouté à la main");
    }

    /**
     * Adds one message per invalid field, so that the front can show it under the field
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
             HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getFieldErrors().forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        exception.getBody().setProperty("errors", errors);
        return super.handleMethodArgumentNotValid(exception, headers, status, request);
    }
}