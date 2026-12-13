package com.rishabh.Bookmyshowbackend.Controllers;

import com.rishabh.Bookmyshowbackend.DTOs.MovieDto;
import com.rishabh.Bookmyshowbackend.Enums.Genre;
import com.rishabh.Bookmyshowbackend.Enums.Language;
import com.rishabh.Bookmyshowbackend.Enums.MovieStatus;
import com.rishabh.Bookmyshowbackend.Service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
@Tag(name = "Movies (Public)", description = "Browse, search, and filter movies")
public class MovieController {

    private final MovieService movieService;

    @GetMapping
    @Operation(summary = "Search and filter movies with pagination")
    public ResponseEntity<Page<MovieDto>> listMovies(
            @RequestParam(required = false) Genre genre,
            @RequestParam(required = false) Language language,
            @RequestParam(required = false) MovieStatus status,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "releaseDate") String sortBy) {
        return ResponseEntity.ok(movieService.searchMovies(genre, language, status, city, q, page, size, sortBy));
    }

    @GetMapping("/{movieId}")
    @Operation(summary = "Get movie details by ID")
    public ResponseEntity<MovieDto> getMovie(@PathVariable Integer movieId) {
        return ResponseEntity.ok(movieService.getMovie(movieId));
    }
}
