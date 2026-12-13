package com.rishabh.Bookmyshowbackend.Controllers;

import com.rishabh.Bookmyshowbackend.DTOs.AdminDashboardDto;
import com.rishabh.Bookmyshowbackend.DTOs.TheaterDto;
import com.rishabh.Bookmyshowbackend.DTOs.TicketDto;
import com.rishabh.Bookmyshowbackend.DTOs.UserProfileDto;
import com.rishabh.Bookmyshowbackend.Enums.AccountStatus;
import com.rishabh.Bookmyshowbackend.Enums.Role;
import com.rishabh.Bookmyshowbackend.Enums.TicketStatus;
import com.rishabh.Bookmyshowbackend.Service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Oversight", description = "Platform metrics, agent approvals, user management, and booking oversight")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get platform-wide KPI metrics")
    public ResponseEntity<AdminDashboardDto> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboardMetrics());
    }

    @GetMapping("/users")
    @Operation(summary = "List users and agents with optional role/status filters")
    public ResponseEntity<Page<UserProfileDto>> listUsers(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) AccountStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(adminService.listUsers(role, status, page, size));
    }

    @PatchMapping("/users/{userId}/status")
    @Operation(summary = "Approve pending agents or suspend/reactivate user accounts")
    public ResponseEntity<UserProfileDto> updateUserStatus(
            @PathVariable Integer userId,
            @RequestParam AccountStatus status) {
        return ResponseEntity.ok(adminService.updateUserStatus(userId, status));
    }

    @GetMapping("/theaters")
    @Operation(summary = "View all theaters across all agents")
    public ResponseEntity<List<TheaterDto>> listAllTheaters() {
        return ResponseEntity.ok(adminService.listAllTheaters());
    }

    @GetMapping("/bookings")
    @Operation(summary = "View all platform bookings with pagination")
    public ResponseEntity<Page<TicketDto>> listAllBookings(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(adminService.listAllBookings(status, page, size));
    }
}
