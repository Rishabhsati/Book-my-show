package com.rishabh.Bookmyshowbackend.Requests;

import com.rishabh.Bookmyshowbackend.Enums.Certificate;
import com.rishabh.Bookmyshowbackend.Enums.Genre;
import com.rishabh.Bookmyshowbackend.Enums.Language;
import com.rishabh.Bookmyshowbackend.Enums.MovieStatus;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class UpdateMovieRequest {

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    @Min(value = 30, message = "Duration must be at least 30 minutes")
    @Max(value = 400, message = "Duration must not exceed 400 minutes")
    private Integer durationMinutes;

    @DecimalMin(value = "0.0", message = "Rating must be between 0.0 and 10.0")
    @DecimalMax(value = "10.0", message = "Rating must be between 0.0 and 10.0")
    private Double rating;

    private LocalDate releaseDate;
    private Genre genre;
    private Language language;
    private Certificate certificate;
    private MovieStatus status;

    @Size(max = 500, message = "Poster URL must not exceed 500 characters")
    private String posterUrl;
}
