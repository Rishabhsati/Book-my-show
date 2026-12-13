package com.rishabh.Bookmyshowbackend.DTOs;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class AdminDashboardDto {
    private long totalUsers;
    private long totalCustomers;
    private long totalAgents;
    private long pendingAgents;
    private long activeTheaters;
    private long totalMovies;
    private long scheduledShows;
    private long confirmedBookings;
    private long cancelledBookings;
    private BigDecimal grossRevenue;
}
