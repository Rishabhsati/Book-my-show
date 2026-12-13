package com.rishabh.Bookmyshowbackend.DTOs;

import com.rishabh.Bookmyshowbackend.Enums.SeatStatus;
import com.rishabh.Bookmyshowbackend.Enums.SeatType;
import com.rishabh.Bookmyshowbackend.Models.ShowSeat;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
public class ShowSeatDto {
    private Integer showSeatId;
    private String seatNo;
    private String rowLabel;
    private Integer seatNumber;
    private SeatType seatType;
    private BigDecimal price;
    private SeatStatus status;

    public static ShowSeatDto from(ShowSeat seat, Instant now) {
        SeatStatus effectiveStatus = seat.isEffectivelyAvailable(now) ? SeatStatus.AVAILABLE : seat.getStatus();
        return ShowSeatDto.builder()
                .showSeatId(seat.getShowSeatId())
                .seatNo(seat.getSeatNo())
                .rowLabel(seat.getRowLabel())
                .seatNumber(seat.getSeatNumber())
                .seatType(seat.getSeatType())
                .price(seat.getPrice())
                .status(effectiveStatus)
                .build();
    }
}
