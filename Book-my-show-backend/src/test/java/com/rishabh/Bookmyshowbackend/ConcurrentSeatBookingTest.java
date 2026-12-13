package com.rishabh.Bookmyshowbackend;

import com.rishabh.Bookmyshowbackend.Enums.*;
import com.rishabh.Bookmyshowbackend.Models.*;
import com.rishabh.Bookmyshowbackend.Repository.*;
import com.rishabh.Bookmyshowbackend.Requests.LockSeatsRequest;
import com.rishabh.Bookmyshowbackend.Security.UserPrincipal;
import com.rishabh.Bookmyshowbackend.Service.TicketService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class ConcurrentSeatBookingTest {

    @Autowired private UserRepository userRepository;
    @Autowired private MovieRepository movieRepository;
    @Autowired private TheaterRepository theaterRepository;
    @Autowired private ScreenRepository screenRepository;
    @Autowired private ShowRepository showRepository;
    @Autowired private ShowSeatRepository showSeatRepository;
    @Autowired private TicketService ticketService;

    @Test
    void onlyOneUserCanLockSameSeatConcurrently() throws Exception {
        User agent = userRepository.save(User.builder()
                .name("Conc Agent")
                .emailId("conc-agent@test.com")
                .mobNo("9444444440")
                .password("hashed")
                .role(Role.AGENT)
                .status(AccountStatus.ACTIVE)
                .build());

        User user1 = userRepository.save(User.builder()
                .name("User One")
                .emailId("conc-u1@test.com")
                .mobNo("9444444441")
                .password("hashed")
                .role(Role.USER)
                .status(AccountStatus.ACTIVE)
                .build());

        User user2 = userRepository.save(User.builder()
                .name("User Two")
                .emailId("conc-u2@test.com")
                .mobNo("9444444442")
                .password("hashed")
                .role(Role.USER)
                .status(AccountStatus.ACTIVE)
                .build());

        Movie movie = movieRepository.save(Movie.builder()
                .movieName("Concurrency Movie")
                .durationMinutes(120)
                .rating(8.5)
                .releaseDate(LocalDate.now())
                .genre(Genre.ACTION)
                .language(Language.ENGLISH)
                .certificate(Certificate.UA)
                .status(MovieStatus.NOW_SHOWING)
                .build());

        Theater theater = theaterRepository.save(Theater.builder()
                .theaterName("Conc Theater")
                .city("Delhi")
                .address("CP, Delhi")
                .status(TheaterStatus.ACTIVE)
                .owner(agent)
                .build());

        Screen screen = screenRepository.save(Screen.builder()
                .name("Screen 1")
                .totalSeats(1)
                .theater(theater)
                .build());

        LocalDate date = LocalDate.now().plusDays(1);
        LocalTime time = LocalTime.of(20, 0);
        Show show = showRepository.save(Show.builder()
                .movie(movie)
                .screen(screen)
                .showDate(date)
                .showTime(time)
                .startAt(LocalDateTime.of(date, time))
                .endAt(LocalDateTime.of(date, time).plusMinutes(135))
                .status(ShowStatus.SCHEDULED)
                .build());

        showSeatRepository.save(ShowSeat.builder()
                .seatNo("A1")
                .rowLabel("A")
                .seatNumber(1)
                .seatType(SeatType.CLASSIC)
                .price(new BigDecimal("250.00"))
                .status(SeatStatus.AVAILABLE)
                .show(show)
                .build());

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        Callable<Void> task1 = () -> attemptLock(user1, show.getShowId(), ready, start, successCount, failureCount);
        Callable<Void> task2 = () -> attemptLock(user2, show.getShowId(), ready, start, successCount, failureCount);

        Future<Void> f1 = pool.submit(task1);
        Future<Void> f2 = pool.submit(task2);
        ready.await(5, TimeUnit.SECONDS);
        start.countDown();

        f1.get(10, TimeUnit.SECONDS);
        f2.get(10, TimeUnit.SECONDS);
        pool.shutdown();

        assertThat(successCount.get()).isEqualTo(1);
        assertThat(failureCount.get()).isEqualTo(1);
    }

    private Void attemptLock(
            User user,
            Integer showId,
            CountDownLatch ready,
            CountDownLatch start,
            AtomicInteger successCount,
            AtomicInteger failureCount) throws InterruptedException {
        try {
            UserPrincipal principal = new UserPrincipal(user);
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())
            );
            LockSeatsRequest req = new LockSeatsRequest();
            req.setShowId(showId);
            req.setSeatNos(List.of("A1"));

            ready.countDown();
            start.await();

            ticketService.lockSeats(req);
            successCount.incrementAndGet();
        } catch (Exception ex) {
            failureCount.incrementAndGet();
        } finally {
            SecurityContextHolder.clearContext();
        }
        return null;
    }
}
