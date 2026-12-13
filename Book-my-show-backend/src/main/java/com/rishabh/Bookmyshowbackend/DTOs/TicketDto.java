package com.rishabh.Bookmyshowbackend.DTOs;

import com.rishabh.Bookmyshowbackend.Enums.PaymentMethod;
import com.rishabh.Bookmyshowbackend.Enums.PaymentStatus;
import com.rishabh.Bookmyshowbackend.Enums.TicketStatus;
import com.rishabh.Bookmyshowbackend.Models.Payment;
import com.rishabh.Bookmyshowbackend.Models.Ticket;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
public class TicketDto {
    private String ticketId;
    private TicketStatus status;
    private Integer showId;
    private String movieName;
    private LocalDate showDate;
    private LocalTime showTime;
    private String theaterName;
    private String theaterAddress;
    private String screenName;
    private String city;
    private List<String> seatList;
    private BigDecimal baseAmount;
    private BigDecimal discountAmount;
    private BigDecimal convenienceFee;
    private BigDecimal totalAmountPaid;
    private String couponCode;
    private Instant lockExpiresAt;
    private Instant bookedAt;
    private Instant cancelledAt;
    private String bookedByEmail;
    private PaymentSummary payment;

    @Data
    @Builder
    public static class PaymentSummary {
        private String paymentId;
        private PaymentMethod paymentMethod;
        private PaymentStatus status;
        private String transactionRef;
        private Instant paidAt;
    }

    public static TicketDto from(Ticket ticket, Payment payment) {
        PaymentSummary paymentSummary = null;
        if (payment != null) {
            paymentSummary = PaymentSummary.builder()
                    .paymentId(payment.getPaymentId())
                    .paymentMethod(payment.getPaymentMethod())
                    .status(payment.getStatus())
                    .transactionRef(payment.getTransactionRef())
                    .paidAt(payment.getPaidAt())
                    .build();
        }
        return TicketDto.builder()
                .ticketId(ticket.getTicketId())
                .status(ticket.getStatus())
                .showId(ticket.getShow().getShowId())
                .movieName(ticket.getMovieName())
                .showDate(ticket.getShowDate())
                .showTime(ticket.getShowTime())
                .theaterName(ticket.getTheaterName())
                .theaterAddress(ticket.getTheaterAddress())
                .screenName(ticket.getScreenName())
                .city(ticket.getCity())
                .seatList(List.copyOf(ticket.getSeatList()))
                .baseAmount(ticket.getBaseAmount())
                .discountAmount(ticket.getDiscountAmount())
                .convenienceFee(ticket.getConvenienceFee())
                .totalAmountPaid(ticket.getTotalAmountPaid())
                .couponCode(ticket.getCouponCode())
                .lockExpiresAt(ticket.getLockExpiresAt())
                .bookedAt(ticket.getBookedAt())
                .cancelledAt(ticket.getCancelledAt())
                .bookedByEmail(ticket.getUser().getEmailId())
                .payment(paymentSummary)
                .build();
    }
}
