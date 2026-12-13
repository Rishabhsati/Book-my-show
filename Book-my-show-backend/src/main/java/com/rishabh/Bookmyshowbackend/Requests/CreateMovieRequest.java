package com.rishabh.Bookmyshowbackend.Requests;

import com.rishabh.Bookmyshowbackend.Enums.Certificate;
import com.rishabh.Bookmyshowbackend.Enums.Genre;
import com.rishabh.Bookmyshowbackend.Enums.Language;
import com.rishabh.Bookmyshowbackend.Enums.MovieStatus;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateMovieRequest {

    @NotBlank(message = "Movie name is required")
    @Size(max = 200, message = "Movie name must not exceed 200 characters")
    private String movieName;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    @NotNull(message = "Duration in minutes is required")
    @Min(value = 30, message = "Duration must be at least 30 minutes")
    @Max(value = 400, message = "Duration must not exceed 400 minutes")
    private Integer durationMinutes;

    @NotNull(message = "Rating is required")
    @DecimalMin(value = "0.0", message = "Rating must be between 0.0 and 10.0")
    @DecimalMax(value = "10.0", message = "Rating must be between 0.0 and 10.0")
    private Double rating;

    @NotNull(message = "Release date is required")
    private LocalDate releaseDate;

    @NotNull(message = "Genre is required")
    private Genre genre;

    @NotNull(message = "Language is required")
    private Language language;

    private Certificate certificate = Certificate.UA;

    private MovieStatus status = MovieStatus.NOW_SHOWING;

    @Size(max = 500, message = "Poster URL must not exceed 500 characters")
    private String posterUrl;
}
