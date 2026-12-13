package com.rishabh.Bookmyshowbackend.DTOs;

import com.rishabh.Bookmyshowbackend.Enums.Certificate;
import com.rishabh.Bookmyshowbackend.Enums.Genre;
import com.rishabh.Bookmyshowbackend.Enums.Language;
import com.rishabh.Bookmyshowbackend.Enums.MovieStatus;
import com.rishabh.Bookmyshowbackend.Models.Movie;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class MovieDto {
    private Integer movieId;
    private String movieName;
    private String description;
    private Integer durationMinutes;
    private Double rating;
    private LocalDate releaseDate;
    private Genre genre;
    private Language language;
    private Certificate certificate;
    private MovieStatus status;
    private String posterUrl;

    public static MovieDto from(Movie movie) {
        return MovieDto.builder()
                .movieId(movie.getMovieId())
                .movieName(movie.getMovieName())
                .description(movie.getDescription())
                .durationMinutes(movie.getDurationMinutes())
                .rating(movie.getRating())
                .releaseDate(movie.getReleaseDate())
                .genre(movie.getGenre())
                .language(movie.getLanguage())
                .certificate(movie.getCertificate())
                .status(movie.getStatus())
                .posterUrl(movie.getPosterUrl())
                .build();
    }
}
