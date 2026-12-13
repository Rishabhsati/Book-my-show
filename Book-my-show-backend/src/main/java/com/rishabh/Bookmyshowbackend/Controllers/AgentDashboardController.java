package com.rishabh.Bookmyshowbackend.Controllers;

import com.rishabh.Bookmyshowbackend.DTOs.AgentDashboardDto;
import com.rishabh.Bookmyshowbackend.DTOs.TicketDto;
import com.rishabh.Bookmyshowbackend.Service.AgentDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
@PreAuthorize("hasRole('AGENT')")
@Tag(name = "Agent Dashboard", description = "Revenue, occupancy, and booking history for the authenticated agent's theaters")
public class AgentDashboardController {

    private final AgentDashboardService agentDashboardService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get KPI metrics for the authenticated agent's theaters")
    public ResponseEntity<AgentDashboardDto> getDashboard() {
        return ResponseEntity.ok(agentDashboardService.getDashboard());
    }

    @GetMapping("/bookings")
    @Operation(summary = "List bookings across the authenticated agent's theaters")
    public ResponseEntity<Page<TicketDto>> getBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(agentDashboardService.getBookings(page, size));
    }
}
