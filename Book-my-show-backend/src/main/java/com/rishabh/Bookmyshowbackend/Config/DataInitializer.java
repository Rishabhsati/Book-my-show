package com.rishabh.Bookmyshowbackend.Config;

import com.rishabh.Bookmyshowbackend.Enums.*;
import com.rishabh.Bookmyshowbackend.Models.*;
import com.rishabh.Bookmyshowbackend.Repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Idempotent sample data seeder for local/dev runs (skipped in 'test' profile).
 */
@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final TheaterRepository theaterRepository;
    private final ScreenRepository screenRepository;
    private final TheaterSeatRepository theaterSeatRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;
        }

        log.info("Seeding initial BookMyShow dev data (Admin, Agent, User, Movies, Theaters, Shows)...");

        userRepository.save(User.builder()
                .name("Platform Admin")
                .emailId("admin@bookmyshow.com")
                .mobNo("9999999999")
                .password(passwordEncoder.encode("Admin@123"))
                .role(Role.ADMIN)
                .status(AccountStatus.ACTIVE)
                .build());

        User agent = userRepository.save(User.builder()
                .name("PVR Cinemas Partner")
                .emailId("agent@pvr.com")
                .mobNo("9888888888")
                .password(passwordEncoder.encode("Agent@123"))
                .role(Role.AGENT)
                .status(AccountStatus.ACTIVE)
                .build());

        userRepository.save(User.builder()
                .name("Rishabh Sharma")
                .emailId("user@bookmyshow.com")
                .mobNo("9777777777")
                .password(passwordEncoder.encode("User@123"))
                .role(Role.USER)
                .status(AccountStatus.ACTIVE)
                .build());

        Movie m1 = movieRepository.save(Movie.builder()
                .movieName("Interstellar: Re-Release")
                .description("A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival.")
                .durationMinutes(169)
                .rating(9.2)
                .releaseDate(LocalDate.now().minusDays(10))
                .genre(Genre.SCIFI)
                .language(Language.ENGLISH)
                .certificate(Certificate.UA)
                .status(MovieStatus.NOW_SHOWING)
                .posterUrl("https://images.unsplash.com/photo-1534447677768-be436bb09401?auto=format&fit=crop&w=600&q=80")
                .build());

        Movie m2 = movieRepository.save(Movie.builder()
                .movieName("Kalki 2898 AD")
                .description("A modern-day avatar of Vishnu descends to Earth to protect humanity from evil forces in a dystopian future.")
                .durationMinutes(180)
                .rating(8.7)
                .releaseDate(LocalDate.now().minusDays(5))
                .genre(Genre.ACTION)
                .language(Language.HINDI)
                .certificate(Certificate.UA)
                .status(MovieStatus.NOW_SHOWING)
                .posterUrl("https://images.unsplash.com/photo-1509198397868-475647b2a1e5?auto=format&fit=crop&w=600&q=80")
                .build());

        Movie m3 = movieRepository.save(Movie.builder()
                .movieName("Stree 2")
                .description("Chanderi faces a new terror as Sarkata abducts women, forcing Vicky and his friends to reunite.")
                .durationMinutes(147)
                .rating(8.4)
                .releaseDate(LocalDate.now().minusDays(3))
                .genre(Genre.COMEDY)
                .language(Language.HINDI)
                .certificate(Certificate.UA)
                .status(MovieStatus.NOW_SHOWING)
                .posterUrl("https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?auto=format&fit=crop&w=600&q=80")
                .build());

        movieRepository.save(Movie.builder()
                .movieName("Mission Horizon")
                .description("An upcoming espionage thriller spanning three continents.")
                .durationMinutes(152)
                .rating(8.0)
                .releaseDate(LocalDate.now().plusDays(14))
                .genre(Genre.THRILLER)
                .language(Language.ENGLISH)
                .certificate(Certificate.UA)
                .status(MovieStatus.UPCOMING)
                .posterUrl("https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=600&q=80")
                .build());

        Theater mumbaiTheater = theaterRepository.save(Theater.builder()
                .theaterName("PVR ICON: Phoenix Palladium")
                .city("Mumbai")
                .address("Lower Parel, Mumbai")
                .status(TheaterStatus.ACTIVE)
                .owner(agent)
                .build());

        Theater blrTheater = theaterRepository.save(Theater.builder()
                .theaterName("INOX: Garuda Mall")
                .city("Bengaluru")
                .address("Magrath Road, Ashok Nagar, Bengaluru")
                .status(TheaterStatus.ACTIVE)
                .owner(agent)
                .build());

        Screen mumbaiScreen1 = createScreenWithSeats(mumbaiTheater, "Screen 1 - IMAX", 3, 3, 1, 10);
        Screen blrScreen1 = createScreenWithSeats(blrTheater, "Audi 1 - Dolby Atmos", 3, 2, 1, 10);

        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDate dayAfter = LocalDate.now().plusDays(2);

        seedShow(m1, mumbaiScreen1, tomorrow, LocalTime.of(14, 0));
        seedShow(m2, mumbaiScreen1, tomorrow, LocalTime.of(18, 30));
        seedShow(m3, mumbaiScreen1, dayAfter, LocalTime.of(16, 0));

        seedShow(m1, blrScreen1, tomorrow, LocalTime.of(15, 0));
        seedShow(m2, blrScreen1, dayAfter, LocalTime.of(19, 0));

        log.info("Seeded dev data successfully. Admin: admin@bookmyshow.com / Admin@123 | Agent: agent@pvr.com / Agent@123 | User: user@bookmyshow.com / User@123");
    }

    private Screen createScreenWithSeats(
            Theater theater,
            String name,
            int classicRows,
            int premiumRows,
            int reclinerRows,
            int seatsPerRow) {
        Screen screen = screenRepository.save(Screen.builder()
                .name(name)
                .totalSeats((classicRows + premiumRows + reclinerRows) * seatsPerRow)
                .theater(theater)
                .build());

        List<TheaterSeat> seats = new ArrayList<>();
        int rowIdx = 0;
        rowIdx = appendSeats(seats, screen, rowIdx, classicRows, seatsPerRow, SeatType.CLASSIC);
        rowIdx = appendSeats(seats, screen, rowIdx, premiumRows, seatsPerRow, SeatType.PREMIUM);
        appendSeats(seats, screen, rowIdx, reclinerRows, seatsPerRow, SeatType.RECLINER);
        theaterSeatRepository.saveAll(seats);
        return screen;
    }

    private int appendSeats(List<TheaterSeat> list, Screen screen, int rowIdx, int rows, int cols, SeatType type) {
        for (int r = 0; r < rows; r++) {
            String rowLabel = String.valueOf((char) ('A' + rowIdx));
            for (int c = 1; c <= cols; c++) {
                list.add(TheaterSeat.builder()
                        .seatNo(rowLabel + c)
                        .rowLabel(rowLabel)
                        .seatNumber(c)
                        .seatType(type)
                        .screen(screen)
                        .build());
            }
            rowIdx++;
        }
        return rowIdx;
    }

    private void seedShow(Movie movie, Screen screen, LocalDate date, LocalTime time) {
        LocalDateTime startAt = LocalDateTime.of(date, time);
        LocalDateTime endAt = startAt.plusMinutes(movie.getDurationMinutes() + 15);
        Show show = showRepository.save(Show.builder()
                .movie(movie)
                .screen(screen)
                .showDate(date)
                .showTime(time)
                .startAt(startAt)
                .endAt(endAt)
                .status(ShowStatus.SCHEDULED)
                .build());

        List<TheaterSeat> layout = theaterSeatRepository.findByScreenScreenIdOrderByRowLabelAscSeatNumberAsc(screen.getScreenId());
        List<ShowSeat> showSeats = layout.stream().map(ts -> {
            BigDecimal price = switch (ts.getSeatType()) {
                case CLASSIC -> new BigDecimal("220.00");
                case PREMIUM -> new BigDecimal("350.00");
                case RECLINER -> new BigDecimal("550.00");
            };
            return ShowSeat.builder()
                    .seatNo(ts.getSeatNo())
                    .rowLabel(ts.getRowLabel())
                    .seatNumber(ts.getSeatNumber())
                    .seatType(ts.getSeatType())
                    .price(price)
                    .status(SeatStatus.AVAILABLE)
                    .show(show)
                    .build();
        }).toList();
        showSeatRepository.saveAll(showSeats);
    }
}
