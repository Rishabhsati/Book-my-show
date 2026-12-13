package com.rishabh.Bookmyshowbackend.Repository;

import com.rishabh.Bookmyshowbackend.Models.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, Integer>, JpaSpecificationExecutor<Movie> {
    Movie findMovieByMovieName(String movieName);

    Optional<Movie> findByMovieNameIgnoreCase(String movieName);

    boolean existsByMovieNameIgnoreCase(String movieName);
}
