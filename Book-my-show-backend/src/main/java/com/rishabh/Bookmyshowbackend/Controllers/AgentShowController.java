package com.rishabh.Bookmyshowbackend.Controllers;

import com.rishabh.Bookmyshowbackend.DTOs.ShowByTheaterDto;
import com.rishabh.Bookmyshowbackend.Requests.AddShowRequest;
import com.rishabh.Bookmyshowbackend.Service.ShowService;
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
@RequestMapping("/api/agent/shows")
@RequiredArgsConstructor
@PreAuthorize("hasRole('AGENT')")
@Tag(name = "Shows (Agent)", description = "Schedule and manage movie shows on owned theater screens")
public class AgentShowController {

    private final ShowService showService;

    @PostMapping
    @Operation(summary = "Schedule a new show on an owned screen and generate show seats")
    public ResponseEntity<ShowByTheaterDto> scheduleShow(@Valid @RequestBody AddShowRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(showService.scheduleShow(request));
    }

    @GetMapping
    @Operation(summary = "List all shows across the authenticated agent's theaters")
    public ResponseEntity<List<ShowByTheaterDto>> listMyShows() {
        return ResponseEntity.ok(showService.getAgentShows());
    }

    @PatchMapping("/{showId}/cancel")
    @Operation(summary = "Cancel a scheduled show that has no booked tickets")
    public ResponseEntity<Void> cancelShow(@PathVariable Integer showId) {
        showService.cancelShow(showId);
        return ResponseEntity.noContent().build();
    }
}
