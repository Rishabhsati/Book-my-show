package com.rishabh.Bookmyshowbackend.DTOs;

import com.rishabh.Bookmyshowbackend.Models.Screen;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ScreenDto {
    private Integer screenId;
    private String name;
    private Integer totalSeats;
    private Integer theaterId;

    public static ScreenDto from(Screen screen) {
        return ScreenDto.builder()
                .screenId(screen.getScreenId())
                .name(screen.getName())
                .totalSeats(screen.getTotalSeats())
                .theaterId(screen.getTheater().getTheaterId())
                .build();
    }
}
