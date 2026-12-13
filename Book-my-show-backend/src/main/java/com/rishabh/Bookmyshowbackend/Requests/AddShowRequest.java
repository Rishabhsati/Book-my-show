package com.rishabh.Bookmyshowbackend.Requests;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AddShowRequest {

    @NotNull(message = "Movie ID is required")
    private Integer movieId;

    @NotNull(message = "Screen ID is required")
    private Integer screenId;

    @NotNull(message = "Show date is required")
    private LocalDate showDate;

    @NotNull(message = "Show time is required")
    private LocalTime showTime;

    @DecimalMin(value = "1.00", message = "Classic seat price must be positive")
    private BigDecimal priceClassic;

    @DecimalMin(value = "1.00", message = "Premium seat price must be positive")
    private BigDecimal pricePremium;

    @DecimalMin(value = "1.00", message = "Recliner seat price must be positive")
    private BigDecimal priceRecliner;
}
