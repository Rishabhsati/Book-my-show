package com.rishabh.Bookmyshowbackend.Repository;

import com.rishabh.Bookmyshowbackend.Models.Screen;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScreenRepository extends JpaRepository<Screen, Integer> {
    List<Screen> findByTheaterTheaterId(Integer theaterId);

    boolean existsByTheaterTheaterIdAndNameIgnoreCase(Integer theaterId, String name);
}
