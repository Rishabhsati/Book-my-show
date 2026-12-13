package com.rishabh.Bookmyshowbackend.Service;

import com.rishabh.Bookmyshowbackend.DTOs.AgentDashboardDto;
import com.rishabh.Bookmyshowbackend.DTOs.TicketDto;
import com.rishabh.Bookmyshowbackend.Enums.TicketStatus;
import com.rishabh.Bookmyshowbackend.Models.Theater;
import com.rishabh.Bookmyshowbackend.Repository.PaymentRepository;
import com.rishabh.Bookmyshowbackend.Repository.ShowRepository;
import com.rishabh.Bookmyshowbackend.Repository.TheaterRepository;
import com.rishabh.Bookmyshowbackend.Repository.TicketRepository;
import com.rishabh.Bookmyshowbackend.Security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AgentDashboardService {

    private final TheaterRepository theaterRepository;
    private final ShowRepository showRepository;
    private final TicketRepository ticketRepository;
    private final PaymentRepository paymentRepository;

    @Transactional(readOnly = true)
    public AgentDashboardDto getDashboard() {
        Integer agentId = SecurityUtils.getCurrentUserId();
        List<Theater> theaters = theaterRepository.findByOwnerUserId(agentId);
        long screensCount = theaters.stream().mapToLong(t -> t.getScreens().size()).sum();
        long showsCount = showRepository.findByTheaterOwner(agentId).size();

        return AgentDashboardDto.builder()
                .theatersCount(theaters.size())
                .screensCount(screensCount)
                .totalShowsCount(showsCount)
                .confirmedBookingsCount(ticketRepository.countConfirmedByOwner(agentId))
                .totalRevenue(ticketRepository.sumConfirmedRevenueByOwner(agentId))
                .build();
    }

    @Transactional(readOnly = true)
    public Page<TicketDto> getBookings(int page, int size) {
        Integer agentId = SecurityUtils.getCurrentUserId();
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50));
        return ticketRepository.findByTheaterOwnerAndStatuses(
                        agentId,
                        List.of(TicketStatus.CONFIRMED, TicketStatus.CANCELLED),
                        pageable)
                .map(t -> TicketDto.from(t, paymentRepository.findByTicketTicketId(t.getTicketId()).orElse(null)));
    }
}
