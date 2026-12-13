package com.rishabh.Bookmyshowbackend.Service;

import com.rishabh.Bookmyshowbackend.Repository.ShowSeatRepository;
import com.rishabh.Bookmyshowbackend.Repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Periodically releases expired seat holds so abandoned checkouts return seats to the pool.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SeatLockScheduler {

    private final ShowSeatRepository showSeatRepository;
    private final TicketRepository ticketRepository;

    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void releaseExpiredSeatLocks() {
        Instant now = Instant.now();
        int releasedSeats = showSeatRepository.releaseExpiredLocks(now);
        int expiredTickets = ticketRepository.expirePendingTickets(now);
        if (releasedSeats > 0 || expiredTickets > 0) {
            log.info("Released {} expired seat lock(s) and expired {} pending ticket(s)", releasedSeats, expiredTickets);
        }
    }
}
