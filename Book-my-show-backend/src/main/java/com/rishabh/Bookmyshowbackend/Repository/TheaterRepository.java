package com.rishabh.Bookmyshowbackend.Repository;

import com.rishabh.Bookmyshowbackend.Enums.TheaterStatus;
import com.rishabh.Bookmyshowbackend.Models.Theater;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TheaterRepository extends JpaRepository<Theater, Integer> {
    Theater findTheaterByTheaterName(String theaterName);

    List<Theater> findByCityIgnoreCaseAndStatus(String city, TheaterStatus status);

    List<Theater> findByStatus(TheaterStatus status);

    List<Theater> findByOwnerUserId(Integer ownerId);

    @Query("SELECT DISTINCT t.city FROM Theater t WHERE t.status = com.rishabh.Bookmyshowbackend.Enums.TheaterStatus.ACTIVE ORDER BY t.city ASC")
    List<String> findDistinctActiveCities();

    long countByStatus(TheaterStatus status);
}
