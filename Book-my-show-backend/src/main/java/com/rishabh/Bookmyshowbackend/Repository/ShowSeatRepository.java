package com.rishabh.Bookmyshowbackend.Repository;

import com.rishabh.Bookmyshowbackend.Enums.SeatStatus;
import com.rishabh.Bookmyshowbackend.Models.ShowSeat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Integer> {

    List<ShowSeat> findByShowShowIdOrderByRowLabelAscSeatNumberAsc(Integer showId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ss FROM ShowSeat ss WHERE ss.show.showId = :showId AND ss.seatNo IN :seatNos")
    List<ShowSeat> findAllByShowIdAndSeatNosForUpdate(
            @Param("showId") Integer showId,
            @Param("seatNos") List<String> seatNos
    );

    @Modifying
    @Query("""
            UPDATE ShowSeat ss
            SET ss.status = com.rishabh.Bookmyshowbackend.Enums.SeatStatus.AVAILABLE,
                ss.lockedByUserId = null,
                ss.lockedUntil = null
            WHERE ss.status = com.rishabh.Bookmyshowbackend.Enums.SeatStatus.LOCKED
              AND ss.lockedUntil < :now
            """)
    int releaseExpiredLocks(@Param("now") Instant now);

    long countByShowShowIdAndStatus(Integer showId, SeatStatus status);
}
