package com.rishabh.Bookmyshowbackend.DTOs;

import com.rishabh.Bookmyshowbackend.Enums.TheaterStatus;
import com.rishabh.Bookmyshowbackend.Models.Theater;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class TheaterDto {
    private Integer theaterId;
    private String theaterName;
    private String city;
    private String address;
    private TheaterStatus status;
    private Integer ownerId;
    private String ownerName;
    private List<ScreenDto> screens;

    public static TheaterDto from(Theater theater) {
        return TheaterDto.builder()
                .theaterId(theater.getTheaterId())
                .theaterName(theater.getTheaterName())
                .city(theater.getCity())
                .address(theater.getAddress())
                .status(theater.getStatus())
                .ownerId(theater.getOwner() != null ? theater.getOwner().getUserId() : null)
                .ownerName(theater.getOwner() != null ? theater.getOwner().getName() : null)
                .screens(theater.getScreens().stream().map(ScreenDto::from).toList())
                .build();
    }
}
