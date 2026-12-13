package com.rishabh.Bookmyshowbackend.Service;

import com.rishabh.Bookmyshowbackend.DTOs.TicketDto;
import com.rishabh.Bookmyshowbackend.Enums.*;
import com.rishabh.Bookmyshowbackend.Exceptions.BusinessRuleException;
import com.rishabh.Bookmyshowbackend.Exceptions.ResourceNotFoundException;
import com.rishabh.Bookmyshowbackend.Exceptions.SeatUnavailableException;
import com.rishabh.Bookmyshowbackend.Exceptions.UnauthorizedActionException;
import com.rishabh.Bookmyshowbackend.Models.*;
import com.rishabh.Bookmyshowbackend.Repository.*;
import com.rishabh.Bookmyshowbackend.Requests.ConfirmBookingRequest;
import com.rishabh.Bookmyshowbackend.Requests.LockSeatsRequest;
import com.rishabh.Bookmyshowbackend.Security.SecurityUtils;
import com.rishabh.Bookmyshowbackend.Security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final PaymentRepository paymentRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final UserRepository userRepository;
    private final CouponService couponService;
    private final NotificationService notificationService;

    @Value("${app.booking.seat-lock-minutes:5}")
    private int seatLockMinutes;

    @Value("${app.booking.cancellation-cutoff-hours:2}")
    private int cancellationCutoffHours;

    @Value("${app.booking.convenience-fee-percent:5.0}")
    private BigDecimal convenienceFeePercent;

    @Transactional
    public TicketDto lockSeats(LockSeatsRequest request) {
        Integer userId = SecurityUtils.getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Show show = showRepository.findById(request.getShowId())
                .orElseThrow(() -> new ResourceNotFoundException("Show not found with id: " + request.getShowId()));

        if (show.getStatus() != ShowStatus.SCHEDULED) {
            throw new BusinessRuleException("This show has been cancelled");
        }
        if (!show.getStartAt().isAfter(LocalDateTime.now())) {
            throw new BusinessRuleException("Cannot book seats for a show that has already started");
        }

        List<String> requestedSeats = request.getSeatNos().stream()
                .map(s -> s.trim().toUpperCase())
                .distinct()
                .toList();

        // Release any previous pending hold by the same user on this show before locking new selection
        expirePreviousUserHolds(userId, show.getShowId());

        // Acquire PESSIMISTIC_WRITE lock on requested seats to prevent concurrent double-booking
        List<ShowSeat> lockedCandidates = showSeatRepository
                .findAllByShowIdAndSeatNosForUpdate(show.getShowId(), requestedSeats);

        if (lockedCandidates.size() != requestedSeats.size()) {
            Set<String> found = new HashSet<>();
            lockedCandidates.forEach(s -> found.add(s.getSeatNo()));
            List<String> missing = requestedSeats.stream().filter(s -> !found.contains(s)).toList();
            throw new SeatUnavailableException("Invalid seat number(s) for this show: " + missing);
        }

        Instant now = Instant.now();
        List<String> unavailable = new ArrayList<>();
        for (ShowSeat seat : lockedCandidates) {
            boolean heldBySameUser = seat.getStatus() == SeatStatus.LOCKED
                    && userId.equals(seat.getLockedByUserId())
                    && seat.getLockedUntil() != null
                    && seat.getLockedUntil().isAfter(now);

            if (!seat.isEffectivelyAvailable(now) && !heldBySameUser) {
                unavailable.add(seat.getSeatNo());
            }
        }
        if (!unavailable.isEmpty()) {
            throw new SeatUnavailableException("Seat(s) no longer available: " + unavailable);
        }

        Instant lockUntil = now.plus(seatLockMinutes, ChronoUnit.MINUTES);
        BigDecimal baseAmount = BigDecimal.ZERO;
        for (ShowSeat seat : lockedCandidates) {
            seat.setStatus(SeatStatus.LOCKED);
            seat.setLockedByUserId(userId);
            seat.setLockedUntil(lockUntil);
            baseAmount = baseAmount.add(seat.getPrice());
        }
        showSeatRepository.saveAll(lockedCandidates);

        BigDecimal convenienceFee = calculateConvenienceFee(baseAmount);
        BigDecimal totalAmount = baseAmount.add(convenienceFee);

        Screen screen = show.getScreen();
        Theater theater = screen.getTheater();

        Ticket ticket = Ticket.builder()
                .status(TicketStatus.PENDING)
                .movieName(show.getMovie().getMovieName())
                .showDate(show.getShowDate())
                .showTime(show.getShowTime())
                .theaterName(theater.getTheaterName())
                .theaterAddress(theater.getAddress())
                .screenName(screen.getName())
                .city(theater.getCity())
                .baseAmount(baseAmount)
                .discountAmount(BigDecimal.ZERO)
                .convenienceFee(convenienceFee)
                .totalAmountPaid(totalAmount)
                .seatList(new ArrayList<>(requestedSeats))
                .lockExpiresAt(lockUntil)
                .user(user)
                .show(show)
                .build();

        ticket = ticketRepository.save(ticket);
        return TicketDto.from(ticket, null);
    }

    @Transactional
    public TicketDto confirmBooking(String ticketId, ConfirmBookingRequest request) {
        Integer userId = SecurityUtils.getCurrentUserId();
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + ticketId));

        if (!ticket.getUser().getUserId().equals(userId)) {
            throw new UnauthorizedActionException("You do not have permission to confirm this booking");
        }
        if (ticket.getStatus() != TicketStatus.PENDING) {
            throw new BusinessRuleException("Booking is already " + ticket.getStatus());
        }

        Instant now = Instant.now();
        if (ticket.getLockExpiresAt() == null || !ticket.getLockExpiresAt().isAfter(now)) {
            ticket.setStatus(TicketStatus.EXPIRED);
            ticketRepository.save(ticket);
            throw new BusinessRuleException("Your seat hold has expired. Please select seats again.");
        }

        List<ShowSeat> seats = showSeatRepository.findAllByShowIdAndSeatNosForUpdate(
                ticket.getShow().getShowId(),
                ticket.getSeatList()
        );

        for (ShowSeat seat : seats) {
            if (seat.getStatus() != SeatStatus.LOCKED || !userId.equals(seat.getLockedByUserId())) {
                throw new SeatUnavailableException("Seat hold lost for seat " + seat.getSeatNo() + ". Please try again.");
            }
        }

        BigDecimal discount = couponService.calculateDiscount(request.getCouponCode(), ticket.getBaseAmount());
        BigDecimal discountedBase = ticket.getBaseAmount().subtract(discount).max(BigDecimal.ZERO);
        BigDecimal totalAmount = discountedBase.add(ticket.getConvenienceFee());

        if (request.isSimulateFailure()) {
            throw new BusinessRuleException("Simulated payment failure. Your seats remain held until lock expiry so you can retry.");
        }

        for (ShowSeat seat : seats) {
            seat.setStatus(SeatStatus.BOOKED);
            seat.setLockedByUserId(null);
            seat.setLockedUntil(null);
        }
        showSeatRepository.saveAll(seats);

        ticket.setDiscountAmount(discount);
        ticket.setCouponCode(request.getCouponCode() != null && !request.getCouponCode().isBlank()
                ? request.getCouponCode().trim().toUpperCase()
                : null);
        ticket.setTotalAmountPaid(totalAmount);
        ticket.setStatus(TicketStatus.CONFIRMED);
        ticket.setBookedAt(now);
        ticket = ticketRepository.save(ticket);

        Payment payment = Payment.builder()
                .ticket(ticket)
                .amount(totalAmount)
                .paymentMethod(request.getPaymentMethod())
                .status(PaymentStatus.SUCCESS)
                .transactionRef("TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase())
                .paidAt(now)
                .build();
        payment = paymentRepository.save(payment);

        notificationService.sendEmail(
                ticket.getUser().getEmailId(),
                "Ticket Confirmed: " + ticket.getMovieName(),
                String.format(
                        "Hello %s,\n\nYour booking is confirmed!\nTicket ID: %s\nMovie: %s\nTheater: %s (%s) - %s\nDate & Time: %s %s\nSeats: %s\nTotal Paid: ₹%s\n\nEnjoy the show!",
                        ticket.getUser().getName(),
                        ticket.getTicketId(),
                        ticket.getMovieName(),
                        ticket.getTheaterName(),
                        ticket.getCity(),
                        ticket.getScreenName(),
                        ticket.getShowDate(),
                        ticket.getShowTime(),
                        String.join(", ", ticket.getSeatList()),
                        ticket.getTotalAmountPaid()
                )
        );

        return TicketDto.from(ticket, payment);
    }

    @Transactional(readOnly = true)
    public List<TicketDto> getMyBookings() {
        Integer userId = SecurityUtils.getCurrentUserId();
        return ticketRepository.findByUserUserIdAndStatusNotOrderByCreatedAtDesc(userId, TicketStatus.EXPIRED)
                .stream()
                .map(t -> TicketDto.from(t, paymentRepository.findByTicketTicketId(t.getTicketId()).orElse(null)))
                .toList();
    }

    @Transactional(readOnly = true)
    public TicketDto getBooking(String ticketId) {
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));

        if (currentUser.getRole() != Role.ADMIN && !ticket.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new UnauthorizedActionException("You do not have permission to view this ticket");
        }
        Payment payment = paymentRepository.findByTicketTicketId(ticketId).orElse(null);
        return TicketDto.from(ticket, payment);
    }

    @Transactional
    public TicketDto cancelTicket(String ticketId) {
        Integer userId = SecurityUtils.getCurrentUserId();
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));

        if (!ticket.getUser().getUserId().equals(userId)) {
            throw new UnauthorizedActionException("You do not have permission to cancel this ticket");
        }
        if (ticket.getStatus() != TicketStatus.CONFIRMED) {
            throw new BusinessRuleException("Only confirmed tickets can be cancelled (current status: " + ticket.getStatus() + ")");
        }

        LocalDateTime cutoff = ticket.getShow().getStartAt().minusHours(cancellationCutoffHours);
        if (!LocalDateTime.now().isBefore(cutoff)) {
            throw new BusinessRuleException("Tickets can only be cancelled at least " + cancellationCutoffHours + " hours before showtime");
        }

        List<ShowSeat> seats = showSeatRepository.findAllByShowIdAndSeatNosForUpdate(
                ticket.getShow().getShowId(),
                ticket.getSeatList()
        );
        for (ShowSeat seat : seats) {
            seat.setStatus(SeatStatus.AVAILABLE);
            seat.setLockedByUserId(null);
            seat.setLockedUntil(null);
        }
        showSeatRepository.saveAll(seats);

        ticket.setStatus(TicketStatus.CANCELLED);
        ticket.setCancelledAt(Instant.now());
        ticket = ticketRepository.save(ticket);

        Payment payment = paymentRepository.findByTicketTicketId(ticketId).orElse(null);
        if (payment != null) {
            payment.setStatus(PaymentStatus.REFUNDED);
            payment = paymentRepository.save(payment);
        }

        notificationService.sendEmail(
                ticket.getUser().getEmailId(),
                "Ticket Cancelled & Refund Initiated: " + ticket.getMovieName(),
                String.format(
                        "Hello %s,\n\nYour ticket (%s) for %s on %s %s has been cancelled. A refund of ₹%s has been initiated.",
                        ticket.getUser().getName(),
                        ticket.getTicketId(),
                        ticket.getMovieName(),
                        ticket.getShowDate(),
                        ticket.getShowTime(),
                        ticket.getTotalAmountPaid()
                )
        );

        return TicketDto.from(ticket, payment);
    }

    private void expirePreviousUserHolds(Integer userId, Integer showId) {
        List<Ticket> pending = ticketRepository.findByUserUserIdAndShowShowIdAndStatus(userId, showId, TicketStatus.PENDING);
        if (pending.isEmpty()) {
            return;
        }
        for (Ticket oldTicket : pending) {
            List<ShowSeat> oldSeats = showSeatRepository.findAllByShowIdAndSeatNosForUpdate(showId, oldTicket.getSeatList());
            for (ShowSeat seat : oldSeats) {
                if (seat.getStatus() == SeatStatus.LOCKED && userId.equals(seat.getLockedByUserId())) {
                    seat.setStatus(SeatStatus.AVAILABLE);
                    seat.setLockedByUserId(null);
                    seat.setLockedUntil(null);
                }
            }
            showSeatRepository.saveAll(oldSeats);
            oldTicket.setStatus(TicketStatus.EXPIRED);
        }
        ticketRepository.saveAll(pending);
    }

    private BigDecimal calculateConvenienceFee(BigDecimal baseAmount) {
        return baseAmount
                .multiply(convenienceFeePercent)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }
}
