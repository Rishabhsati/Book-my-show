package com.rishabh.Bookmyshowbackend.Requests;

import com.rishabh.Bookmyshowbackend.Enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ConfirmBookingRequest {

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    private String couponCode;

    /**
     * Optional flag for testing simulated payment gateway failures.
     */
    private boolean simulateFailure = false;
}
