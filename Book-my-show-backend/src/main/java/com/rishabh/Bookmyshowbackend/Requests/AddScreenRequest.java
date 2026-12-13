package com.rishabh.Bookmyshowbackend.Requests;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddScreenRequest {

    @NotBlank(message = "Screen name is required")
    @Size(max = 100, message = "Screen name must not exceed 100 characters")
    private String name;

    @Valid
    private AddTheaterSeatsRequest seatLayout;
}
