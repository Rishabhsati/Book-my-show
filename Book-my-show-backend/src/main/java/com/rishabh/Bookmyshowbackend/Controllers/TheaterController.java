package com.rishabh.Bookmyshowbackend.Controllers;

import com.rishabh.Bookmyshowbackend.DTOs.TheaterDto;
import com.rishabh.Bookmyshowbackend.DTOs.TheaterSeatDto;
import com.rishabh.Bookmyshowbackend.Service.TheaterSeatService;
import com.rishabh.Bookmyshowbackend.Service.TheaterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Theaters & Cities (Public)", description = "Browse active cities, theaters, and screen layouts")
public class TheaterController {

    private final TheaterService theaterService;
    private final TheaterSeatService theaterSeatService;

    @GetMapping("/cities")
    @Operation(summary = "List cities that have active theaters")
    public ResponseEntity<List<String>> getCities() {
        return ResponseEntity.ok(theaterService.getActiveCities());
    }

    @GetMapping("/theaters")
    @Operation(summary = "List active theaters, optionally filtered by city")
    public ResponseEntity<List<TheaterDto>> listTheaters(@RequestParam(required = false) String city) {
        return ResponseEntity.ok(theaterService.getPublicTheaters(city));
    }

    @GetMapping("/theaters/{theaterId}")
    @Operation(summary = "Get theater details including screens")
    public ResponseEntity<TheaterDto> getTheater(@PathVariable Integer theaterId) {
        return ResponseEntity.ok(theaterService.getTheater(theaterId));
    }

    @GetMapping("/theaters/screens/{screenId}/seats")
    @Operation(summary = "View physical seat layout of a screen")
    public ResponseEntity<List<TheaterSeatDto>> getScreenSeats(@PathVariable Integer screenId) {
        return ResponseEntity.ok(theaterSeatService.getScreenSeats(screenId));
    }
}
