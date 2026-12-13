package com.rishabh.Bookmyshowbackend.Controllers;

import com.rishabh.Bookmyshowbackend.DTOs.MovieDto;
import com.rishabh.Bookmyshowbackend.Enums.MovieStatus;
import com.rishabh.Bookmyshowbackend.Requests.CreateMovieRequest;
import com.rishabh.Bookmyshowbackend.Requests.UpdateMovieRequest;
import com.rishabh.Bookmyshowbackend.Service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/movies")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Movies (Admin)", description = "Admin management of the master movie catalog")
public class AdminMovieController {

    private final MovieService movieService;

    @PostMapping
    @Operation(summary = "Add a new movie to the catalog")
    public ResponseEntity<MovieDto> createMovie(@Valid @RequestBody CreateMovieRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movieService.createMovie(request));
    }

    @PutMapping("/{movieId}")
    @Operation(summary = "Update an existing movie")
    public ResponseEntity<MovieDto> updateMovie(
            @PathVariable Integer movieId,
            @Valid @RequestBody UpdateMovieRequest request) {
        return ResponseEntity.ok(movieService.updateMovie(movieId, request));
    }

    @PatchMapping("/{movieId}/status")
    @Operation(summary = "Change movie status (NOW_SHOWING, UPCOMING, ARCHIVED)")
    public ResponseEntity<MovieDto> updateMovieStatus(
            @PathVariable Integer movieId,
            @RequestParam MovieStatus status) {
        return ResponseEntity.ok(movieService.updateStatus(movieId, status));
    }

    @DeleteMapping("/{movieId}")
    @Operation(summary = "Delete unused movie or archive movie with existing shows")
    public ResponseEntity<Void> deleteMovie(@PathVariable Integer movieId) {
        movieService.deleteOrArchiveMovie(movieId);
        return ResponseEntity.noContent().build();
    }
}
