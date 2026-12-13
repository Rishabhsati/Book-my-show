package com.rishabh.Bookmyshowbackend.Models;

import com.rishabh.Bookmyshowbackend.Enums.SeatType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "theater_seat",
        uniqueConstraints = @UniqueConstraint(name = "uk_screen_seat_no", columnNames = {"screen_id", "seat_no"})
)
@NoArgsConstructor
@Builder
@AllArgsConstructor
@Getter
@Setter
public class TheaterSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer theaterSeatId;

    @Column(name = "seat_no", nullable = false)
    private String seatNo;

    @Column(name = "row_label", nullable = false, length = 10)
    private String rowLabel;

    @Column(name = "seat_number", nullable = false)
    private Integer seatNumber;

    @Enumerated(value = EnumType.STRING)
    @Column(name = "seat_type", nullable = false)
    private SeatType seatType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;
}
