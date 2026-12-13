package com.rishabh.Bookmyshowbackend.DTOs;

import com.rishabh.Bookmyshowbackend.Enums.ShowStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
public class ShowByMovieDto {
    private Integer theaterId;
    private String theaterName;
    private String theaterAddress;
    private String city;
    private List<ShowSlotDto> shows;

    @Data
    @Builder
    public static class ShowSlotDto {
        private Integer showId;
        private Integer screenId;
        private String screenName;
        private LocalDate showDate;
        private LocalTime showTime;
        private LocalTime endTime;
        private ShowStatus status;
        private long availableSeats;
        private long totalSeats;
        private BigDecimal minPrice;
    }
}
