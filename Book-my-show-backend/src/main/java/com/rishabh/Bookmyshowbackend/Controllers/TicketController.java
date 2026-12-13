package com.rishabh.Bookmyshowbackend.Controllers;

import com.rishabh.Bookmyshowbackend.DTOs.TicketDto;
import com.rishabh.Bookmyshowbackend.Requests.ConfirmBookingRequest;
import com.rishabh.Bookmyshowbackend.Requests.LockSeatsRequest;
import com.rishabh.Bookmyshowbackend.Service.CouponService;
import com.rishabh.Bookmyshowbackend.Service.TicketService;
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
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings (User)", description = "Concurrent seat locking, payment confirmation, ticket wallet, and cancellations")
public class TicketController {

    private final TicketService ticketService;
    private final CouponService couponService;

    @PostMapping("/lock")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Temporarily hold selected seats (5 min) and create a pending booking")
    public ResponseEntity<TicketDto> lockSeats(@Valid @RequestBody LockSeatsRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketService.lockSeats(request));
    }

    @PostMapping("/{ticketId}/confirm")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Apply optional coupon, simulate payment, and confirm ticket")
    public ResponseEntity<TicketDto> confirmBooking(
            @PathVariable String ticketId,
            @Valid @RequestBody ConfirmBookingRequest request) {
        return ResponseEntity.ok(ticketService.confirmBooking(ticketId, request));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "List authenticated user's bookings")
    public ResponseEntity<List<TicketDto>> getMyBookings() {
        return ResponseEntity.ok(ticketService.getMyBookings());
    }

    @GetMapping("/coupons")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "List active promotional coupon codes")
    public ResponseEntity<List<CouponService.CouponInfo>> getCoupons() {
        return ResponseEntity.ok(couponService.getAvailableCoupons());
    }

    @GetMapping("/{ticketId}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(summary = "Get e-ticket details")
    public ResponseEntity<TicketDto> getBooking(@PathVariable String ticketId) {
        return ResponseEntity.ok(ticketService.getBooking(ticketId));
    }

    @PostMapping("/{ticketId}/cancel")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Cancel a confirmed ticket before showtime cutoff and release seats")
    public ResponseEntity<TicketDto> cancelBooking(@PathVariable String ticketId) {
        return ResponseEntity.ok(ticketService.cancelTicket(ticketId));
    }
}
