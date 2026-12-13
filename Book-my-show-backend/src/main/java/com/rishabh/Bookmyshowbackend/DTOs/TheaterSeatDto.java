package com.rishabh.Bookmyshowbackend.DTOs;

import com.rishabh.Bookmyshowbackend.Enums.SeatType;
import com.rishabh.Bookmyshowbackend.Models.TheaterSeat;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TheaterSeatDto {
    private Integer theaterSeatId;
    private String seatNo;
    private String rowLabel;
    private Integer seatNumber;
    private SeatType seatType;

    public static TheaterSeatDto from(TheaterSeat seat) {
        return TheaterSeatDto.builder()
                .theaterSeatId(seat.getTheaterSeatId())
                .seatNo(seat.getSeatNo())
                .rowLabel(seat.getRowLabel())
                .seatNumber(seat.getSeatNumber())
                .seatType(seat.getSeatType())
                .build();
    }
}
