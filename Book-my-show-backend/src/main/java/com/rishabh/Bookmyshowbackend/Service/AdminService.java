package com.rishabh.Bookmyshowbackend.Service;

import com.rishabh.Bookmyshowbackend.DTOs.AdminDashboardDto;
import com.rishabh.Bookmyshowbackend.DTOs.TheaterDto;
import com.rishabh.Bookmyshowbackend.DTOs.TicketDto;
import com.rishabh.Bookmyshowbackend.DTOs.UserProfileDto;
import com.rishabh.Bookmyshowbackend.Enums.*;
import com.rishabh.Bookmyshowbackend.Exceptions.BusinessRuleException;
import com.rishabh.Bookmyshowbackend.Exceptions.ResourceNotFoundException;
import com.rishabh.Bookmyshowbackend.Models.User;
import com.rishabh.Bookmyshowbackend.Repository.*;
import com.rishabh.Bookmyshowbackend.Security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final TheaterRepository theaterRepository;
    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;
    private final TicketRepository ticketRepository;
    private final PaymentRepository paymentRepository;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public AdminDashboardDto getDashboardMetrics() {
        return AdminDashboardDto.builder()
                .totalUsers(userRepository.count())
                .totalCustomers(userRepository.countByRole(Role.USER))
                .totalAgents(userRepository.countByRole(Role.AGENT))
                .pendingAgents(userRepository.countByRoleAndStatus(Role.AGENT, AccountStatus.PENDING_APPROVAL))
                .activeTheaters(theaterRepository.countByStatus(TheaterStatus.ACTIVE))
                .totalMovies(movieRepository.count())
                .scheduledShows(showRepository.countByStatus(ShowStatus.SCHEDULED))
                .confirmedBookings(ticketRepository.countByStatus(TicketStatus.CONFIRMED))
                .cancelledBookings(ticketRepository.countByStatus(TicketStatus.CANCELLED))
                .grossRevenue(ticketRepository.sumConfirmedRevenue())
                .build();
    }

    @Transactional(readOnly = true)
    public Page<UserProfileDto> listUsers(Role role, AccountStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> users;
        if (role != null && status != null) {
            users = userRepository.findByRoleAndStatus(role, status, pageable);
        } else if (role != null) {
            users = userRepository.findByRole(role, pageable);
        } else {
            users = userRepository.findAll(pageable);
        }
        return users.map(UserProfileDto::from);
    }

    @Transactional
    public UserProfileDto updateUserStatus(Integer userId, AccountStatus newStatus) {
        Integer adminId = SecurityUtils.getCurrentUserId();
        if (adminId.equals(userId)) {
            throw new BusinessRuleException("Administrators cannot change their own account status");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        AccountStatus previousStatus = user.getStatus();
        user.setStatus(newStatus);
        user = userRepository.save(user);

        if (user.getRole() == Role.AGENT && previousStatus == AccountStatus.PENDING_APPROVAL && newStatus == AccountStatus.ACTIVE) {
            notificationService.sendEmail(
                    user.getEmailId(),
                    "Your BookMyShow Partner Account is Approved!",
                    "Hello " + user.getName() + ",\n\nCongratulations! Your Agent account has been approved. You can now log in, create theaters, and schedule movie shows."
            );
        }

        return UserProfileDto.from(user);
    }

    @Transactional(readOnly = true)
    public java.util.List<TheaterDto> listAllTheaters() {
        return theaterRepository.findAll().stream().map(TheaterDto::from).toList();
    }

    @Transactional(readOnly = true)
    public Page<TicketDto> listAllBookings(TicketStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50));
        var tickets = (status != null)
                ? ticketRepository.findByStatusOrderByCreatedAtDesc(status, pageable)
                : ticketRepository.findAllByOrderByCreatedAtDesc(pageable);
        return tickets.map(t -> TicketDto.from(t, paymentRepository.findByTicketTicketId(t.getTicketId()).orElse(null)));
    }
}
