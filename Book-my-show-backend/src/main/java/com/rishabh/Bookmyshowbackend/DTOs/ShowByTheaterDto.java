package com.rishabh.Bookmyshowbackend.DTOs;

import com.rishabh.Bookmyshowbackend.Enums.ShowStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
public class ShowByTheaterDto {
    private Integer showId;
    private Integer movieId;
    private String movieName;
    private String posterUrl;
    private Integer durationMinutes;
    private Integer screenId;
    private String screenName;
    private Integer theaterId;
    private String theaterName;
    private String city;
    private LocalDate showDate;
    private LocalTime showTime;
    private LocalTime endTime;
    private ShowStatus status;
    private long availableSeats;
    private long totalSeats;
    private BigDecimal minPrice;
}
