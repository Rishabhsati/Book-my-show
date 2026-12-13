package com.rishabh.Bookmyshowbackend.Controllers;

import com.rishabh.Bookmyshowbackend.DTOs.ShowByMovieDto;
import com.rishabh.Bookmyshowbackend.DTOs.ShowByTheaterDto;
import com.rishabh.Bookmyshowbackend.DTOs.ShowSeatMapDto;
import com.rishabh.Bookmyshowbackend.Service.ShowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/shows")
@RequiredArgsConstructor
@Tag(name = "Shows & Seat Map (Public)", description = "Browse showtimes by movie/theater and view live seat availability")
public class ShowController {

    private final ShowService showService;

    @GetMapping("/by-movie")
    @Operation(summary = "Get upcoming showtimes for a movie grouped by theater, optionally filtered by city and date")
    public ResponseEntity<List<ShowByMovieDto>> getShowsByMovie(
            @RequestParam Integer movieId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(showService.getShowsByMovie(movieId, city, date));
    }

    @GetMapping("/by-theater")
    @Operation(summary = "Get upcoming showtimes at a theater, optionally filtered by date")
    public ResponseEntity<List<ShowByTheaterDto>> getShowsByTheater(
            @RequestParam Integer theaterId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(showService.getShowsByTheater(theaterId, date));
    }

    @GetMapping("/{showId}/seats")
    @Operation(summary = "Get the full seat map and real-time availability for a show")
    public ResponseEntity<ShowSeatMapDto> getShowSeatMap(@PathVariable Integer showId) {
        return ResponseEntity.ok(showService.getShowSeatMap(showId));
    }
}
