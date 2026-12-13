package com.rishabh.Bookmyshowbackend.Models;

import com.rishabh.Bookmyshowbackend.Enums.SeatStatus;
import com.rishabh.Bookmyshowbackend.Enums.SeatType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
        name = "show_seats",
        uniqueConstraints = @UniqueConstraint(name = "uk_show_seat_no", columnNames = {"show_id", "seat_no"})
)
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ShowSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer showSeatId;

    @Column(name = "seat_no", nullable = false)
    private String seatNo;

    @Column(name = "row_label", nullable = false, length = 10)
    private String rowLabel;

    @Column(name = "seat_number", nullable = false)
    private Integer seatNumber;

    @Enumerated(value = EnumType.STRING)
    @Column(name = "seat_type", nullable = false)
    private SeatType seatType;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SeatStatus status = SeatStatus.AVAILABLE;

    @Column(name = "locked_by_user_id")
    private Integer lockedByUserId;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "show_id", nullable = false)
    private Show show;

    @Version
    private Long version;

    public boolean isEffectivelyAvailable(Instant now) {
        return status == SeatStatus.AVAILABLE
                || (status == SeatStatus.LOCKED && lockedUntil != null && lockedUntil.isBefore(now));
    }
}
