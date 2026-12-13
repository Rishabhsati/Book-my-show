package com.rishabh.Bookmyshowbackend.Repository;

import com.rishabh.Bookmyshowbackend.Enums.TicketStatus;
import com.rishabh.Bookmyshowbackend.Models.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, String> {

    List<Ticket> findByUserUserIdAndStatusNotOrderByCreatedAtDesc(Integer userId, TicketStatus excludedStatus);

    List<Ticket> findByUserUserIdAndShowShowIdAndStatus(Integer userId, Integer showId, TicketStatus status);

    @Query("""
            SELECT t FROM Ticket t
            WHERE t.show.screen.theater.owner.userId = :ownerId
              AND t.status IN :statuses
            ORDER BY t.createdAt DESC
            """)
    Page<Ticket> findByTheaterOwnerAndStatuses(
            @Param("ownerId") Integer ownerId,
            @Param("statuses") List<TicketStatus> statuses,
            Pageable pageable
    );

    Page<Ticket> findByStatusOrderByCreatedAtDesc(TicketStatus status, Pageable pageable);

    Page<Ticket> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Modifying
    @Query("""
            UPDATE Ticket t
            SET t.status = com.rishabh.Bookmyshowbackend.Enums.TicketStatus.EXPIRED
            WHERE t.status = com.rishabh.Bookmyshowbackend.Enums.TicketStatus.PENDING
              AND t.lockExpiresAt < :now
            """)
    int expirePendingTickets(@Param("now") Instant now);

    long countByStatus(TicketStatus status);

    @Query("SELECT COALESCE(SUM(t.totalAmountPaid), 0) FROM Ticket t WHERE t.status = com.rishabh.Bookmyshowbackend.Enums.TicketStatus.CONFIRMED")
    BigDecimal sumConfirmedRevenue();

    @Query("""
            SELECT COALESCE(SUM(t.totalAmountPaid), 0) FROM Ticket t
            WHERE t.status = com.rishabh.Bookmyshowbackend.Enums.TicketStatus.CONFIRMED
              AND t.show.screen.theater.owner.userId = :ownerId
            """)
    BigDecimal sumConfirmedRevenueByOwner(@Param("ownerId") Integer ownerId);

    @Query("""
            SELECT COUNT(t) FROM Ticket t
            WHERE t.status = com.rishabh.Bookmyshowbackend.Enums.TicketStatus.CONFIRMED
              AND t.show.screen.theater.owner.userId = :ownerId
            """)
    long countConfirmedByOwner(@Param("ownerId") Integer ownerId);
}
