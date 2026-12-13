package com.rishabh.Bookmyshowbackend.Repository;

import com.rishabh.Bookmyshowbackend.Enums.ShowStatus;
import com.rishabh.Bookmyshowbackend.Models.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ShowRepository extends JpaRepository<Show, Integer> {

    boolean existsByMovieMovieId(Integer movieId);

    boolean existsByScreenScreenId(Integer screenId);

    @Query("""
            SELECT COUNT(s) > 0 FROM Show s
            WHERE s.screen.screenId = :screenId
              AND s.status = com.rishabh.Bookmyshowbackend.Enums.ShowStatus.SCHEDULED
              AND s.startAt < :endAt
              AND s.endAt > :startAt
            """)
    boolean existsOverlappingShow(
            @Param("screenId") Integer screenId,
            @Param("startAt") LocalDateTime startAt,
            @Param("endAt") LocalDateTime endAt
    );

    @Query("""
            SELECT s FROM Show s
            JOIN FETCH s.screen sc
            JOIN FETCH sc.theater t
            JOIN FETCH s.movie m
            WHERE m.movieId = :movieId
              AND s.status = com.rishabh.Bookmyshowbackend.Enums.ShowStatus.SCHEDULED
              AND t.status = com.rishabh.Bookmyshowbackend.Enums.TheaterStatus.ACTIVE
              AND (:city IS NULL OR LOWER(t.city) = LOWER(:city))
              AND (:showDate IS NULL OR s.showDate = :showDate)
              AND s.startAt >= :minStartAt
            ORDER BY t.theaterName ASC, s.showDate ASC, s.showTime ASC
            """)
    List<Show> findScheduledShowsByMovie(
            @Param("movieId") Integer movieId,
            @Param("city") String city,
            @Param("showDate") LocalDate showDate,
            @Param("minStartAt") LocalDateTime minStartAt
    );

    @Query("""
            SELECT s FROM Show s
            JOIN FETCH s.screen sc
            JOIN FETCH sc.theater t
            JOIN FETCH s.movie m
            WHERE t.theaterId = :theaterId
              AND s.status = com.rishabh.Bookmyshowbackend.Enums.ShowStatus.SCHEDULED
              AND (:showDate IS NULL OR s.showDate = :showDate)
              AND s.startAt >= :minStartAt
            ORDER BY s.showDate ASC, s.showTime ASC
            """)
    List<Show> findScheduledShowsByTheater(
            @Param("theaterId") Integer theaterId,
            @Param("showDate") LocalDate showDate,
            @Param("minStartAt") LocalDateTime minStartAt
    );

    @Query("""
            SELECT s FROM Show s
            JOIN FETCH s.screen sc
            JOIN FETCH sc.theater t
            JOIN FETCH s.movie m
            WHERE t.owner.userId = :ownerId
            ORDER BY s.showDate DESC, s.showTime DESC
            """)
    List<Show> findByTheaterOwner(@Param("ownerId") Integer ownerId);

    @Query("SELECT DISTINCT s.movie.movieId FROM Show s WHERE s.status = :status AND LOWER(s.screen.theater.city) = LOWER(:city) AND s.startAt >= :now")
    List<Integer> findActiveMovieIdsInCity(
            @Param("city") String city,
            @Param("status") ShowStatus status,
            @Param("now") LocalDateTime now
    );

    long countByStatus(ShowStatus status);
}
