package com.rishabh.Bookmyshowbackend.Controllers;

import com.rishabh.Bookmyshowbackend.DTOs.ScreenDto;
import com.rishabh.Bookmyshowbackend.DTOs.TheaterDto;
import com.rishabh.Bookmyshowbackend.DTOs.TheaterSeatDto;
import com.rishabh.Bookmyshowbackend.Requests.AddScreenRequest;
import com.rishabh.Bookmyshowbackend.Requests.AddTheaterRequest;
import com.rishabh.Bookmyshowbackend.Requests.AddTheaterSeatsRequest;
import com.rishabh.Bookmyshowbackend.Service.TheaterSeatService;
import com.rishabh.Bookmyshowbackend.Service.TheaterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
@PreAuthorize("hasRole('AGENT')")
@Tag(name = "Theaters & Screens (Agent)", description = "Theater partner endpoints to manage owned theaters, screens, and seat layouts")
public class AgentTheaterController {

    private final TheaterService theaterService;
    private final TheaterSeatService theaterSeatService;

    @PostMapping("/theaters")
    @Operation(summary = "Create a new theater owned by the authenticated agent")
    public ResponseEntity<TheaterDto> createTheater(@Valid @RequestBody AddTheaterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(theaterService.createTheater(request));
    }

    @GetMapping("/theaters")
    @Operation(summary = "List all theaters owned by the authenticated agent")
    public ResponseEntity<List<TheaterDto>> getMyTheaters() {
        return ResponseEntity.ok(theaterService.getMyTheaters());
    }

    @PostMapping("/theaters/{theaterId}/screens")
    @Operation(summary = "Add a screen (and optional seat layout) to an owned theater")
    public ResponseEntity<ScreenDto> addScreen(
            @PathVariable Integer theaterId,
            @Valid @RequestBody AddScreenRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(theaterService.addScreenToTheater(theaterId, request));
    }

    @PostMapping("/screens/{screenId}/seats")
    @Operation(summary = "Configure or replace the seat layout for an owned screen")
    public ResponseEntity<List<TheaterSeatDto>> configureSeats(
            @PathVariable Integer screenId,
            @Valid @RequestBody AddTheaterSeatsRequest request) {
        return ResponseEntity.ok(theaterSeatService.configureScreenSeats(screenId, request));
    }
}
