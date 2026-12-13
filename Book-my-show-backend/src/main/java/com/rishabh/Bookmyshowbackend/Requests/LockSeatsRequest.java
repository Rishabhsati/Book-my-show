package com.rishabh.Bookmyshowbackend.Requests;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class LockSeatsRequest {

    @NotNull(message = "Show ID is required")
    private Integer showId;

    @NotEmpty(message = "At least one seat must be selected")
    @Size(max = 10, message = "You can book at most 10 seats per transaction")
    private List<String> seatNos;
}
