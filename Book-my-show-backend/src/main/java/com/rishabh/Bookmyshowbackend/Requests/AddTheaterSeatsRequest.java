package com.rishabh.Bookmyshowbackend.Requests;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddTheaterSeatsRequest {

    @NotNull(message = "Seats per row is required")
    @Min(value = 4, message = "Seats per row must be at least 4")
    @Max(value = 20, message = "Seats per row must not exceed 20")
    private Integer seatsPerRow = 10;

    @Min(value = 0, message = "Classic rows cannot be negative")
    @Max(value = 15, message = "Classic rows cannot exceed 15")
    private int classicRows;

    @Min(value = 0, message = "Premium rows cannot be negative")
    @Max(value = 15, message = "Premium rows cannot exceed 15")
    private int premiumRows;

    @Min(value = 0, message = "Recliner rows cannot be negative")
    @Max(value = 10, message = "Recliner rows cannot exceed 10")
    private int reclinerRows;
}
