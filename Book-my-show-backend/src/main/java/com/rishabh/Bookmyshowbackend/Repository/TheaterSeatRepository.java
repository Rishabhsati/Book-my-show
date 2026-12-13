package com.rishabh.Bookmyshowbackend.Repository;

import com.rishabh.Bookmyshowbackend.Models.TheaterSeat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TheaterSeatRepository extends JpaRepository<TheaterSeat, Integer> {
    List<TheaterSeat> findByScreenScreenIdOrderByRowLabelAscSeatNumberAsc(Integer screenId);

    boolean existsByScreenScreenId(Integer screenId);

    void deleteByScreenScreenId(Integer screenId);
}
