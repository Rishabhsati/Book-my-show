package com.rishabh.Bookmyshowbackend.DTOs;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class ShowSeatMapDto {
    private Integer showId;
    private Integer movieId;
    private String movieName;
    private Integer durationMinutes;
    private Integer theaterId;
    private String theaterName;
    private String theaterAddress;
    private String city;
    private Integer screenId;
    private String screenName;
    private LocalDate showDate;
    private LocalTime showTime;
    private Map<String, List<ShowSeatDto>> rows;
}
