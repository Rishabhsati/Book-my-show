package com.rishabh.Bookmyshowbackend.DTOs;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class AgentDashboardDto {
    private long theatersCount;
    private long screensCount;
    private long totalShowsCount;
    private long confirmedBookingsCount;
    private BigDecimal totalRevenue;
}
