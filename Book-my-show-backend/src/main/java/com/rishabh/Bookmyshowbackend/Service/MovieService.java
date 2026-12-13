package com.rishabh.Bookmyshowbackend.Service;

import com.rishabh.Bookmyshowbackend.DTOs.MovieDto;
import com.rishabh.Bookmyshowbackend.Enums.Genre;
import com.rishabh.Bookmyshowbackend.Enums.Language;
import com.rishabh.Bookmyshowbackend.Enums.MovieStatus;
import com.rishabh.Bookmyshowbackend.Exceptions.DuplicateResourceException;
import com.rishabh.Bookmyshowbackend.Exceptions.ResourceNotFoundException;
import com.rishabh.Bookmyshowbackend.Models.Movie;
import com.rishabh.Bookmyshowbackend.Repository.MovieRepository;
import com.rishabh.Bookmyshowbackend.Repository.ShowRepository;
import com.rishabh.Bookmyshowbackend.Requests.CreateMovieRequest;
import com.rishabh.Bookmyshowbackend.Requests.UpdateMovieRequest;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;

    @Transactional
    public MovieDto createMovie(CreateMovieRequest request) {
        String title = request.getMovieName().trim();
        if (movieRepository.existsByMovieNameIgnoreCase(title)) {
            throw new DuplicateResourceException("Movie '" + title + "' already exists in the catalog");
        }

        Movie movie = Movie.builder()
                .movieName(title)
                .description(request.getDescription())
                .durationMinutes(request.getDurationMinutes())
                .rating(request.getRating())
                .releaseDate(request.getReleaseDate())
                .genre(request.getGenre())
                .language(request.getLanguage())
                .certificate(request.getCertificate() != null ? request.getCertificate() : com.rishabh.Bookmyshowbackend.Enums.Certificate.UA)
                .status(request.getStatus() != null ? request.getStatus() : MovieStatus.NOW_SHOWING)
                .posterUrl(request.getPosterUrl())
                .build();

        return MovieDto.from(movieRepository.save(movie));
    }

    @Transactional
    public MovieDto updateMovie(Integer movieId, UpdateMovieRequest request) {
        Movie movie = getMovieEntity(movieId);

        if (request.getDescription() != null) movie.setDescription(request.getDescription());
        if (request.getDurationMinutes() != null) movie.setDurationMinutes(request.getDurationMinutes());
        if (request.getRating() != null) movie.setRating(request.getRating());
        if (request.getReleaseDate() != null) movie.setReleaseDate(request.getReleaseDate());
        if (request.getGenre() != null) movie.setGenre(request.getGenre());
        if (request.getLanguage() != null) movie.setLanguage(request.getLanguage());
        if (request.getCertificate() != null) movie.setCertificate(request.getCertificate());
        if (request.getStatus() != null) movie.setStatus(request.getStatus());
        if (request.getPosterUrl() != null) movie.setPosterUrl(request.getPosterUrl());

        return MovieDto.from(movieRepository.save(movie));
    }

    @Transactional
    public MovieDto updateStatus(Integer movieId, MovieStatus status) {
        Movie movie = getMovieEntity(movieId);
        movie.setStatus(status);
        return MovieDto.from(movieRepository.save(movie));
    }

    @Transactional
    public void deleteOrArchiveMovie(Integer movieId) {
        Movie movie = getMovieEntity(movieId);
        if (showRepository.existsByMovieMovieId(movieId)) {
            // Preserve historical integrity of shows/tickets by archiving instead of hard delete
            movie.setStatus(MovieStatus.ARCHIVED);
            movieRepository.save(movie);
        } else {
            movieRepository.delete(movie);
        }
    }

    public MovieDto getMovie(Integer movieId) {
        return MovieDto.from(getMovieEntity(movieId));
    }

    public Page<MovieDto> searchMovies(
            Genre genre,
            Language language,
            MovieStatus status,
            String city,
            String query,
            int page,
            int size,
            String sortBy) {

        String safeSort = switch (sortBy != null ? sortBy : "releaseDate") {
            case "rating", "movieName", "releaseDate", "durationMinutes" -> sortBy;
            default -> "releaseDate";
        };
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, safeSort)
        );

        List<Integer> cityMovieIds = null;
        if (city != null && !city.isBlank()) {
            cityMovieIds = showRepository.findActiveMovieIdsInCity(
                    city.trim(),
                    com.rishabh.Bookmyshowbackend.Enums.ShowStatus.SCHEDULED,
                    LocalDateTime.now()
            );
            if (cityMovieIds.isEmpty()) {
                return Page.empty(pageable);
            }
        }

        List<Integer> finalCityMovieIds = cityMovieIds;
        Specification<Movie> spec = (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (finalCityMovieIds != null) {
                predicates.add(root.get("movieId").in(finalCityMovieIds));
            }
            if (genre != null) {
                predicates.add(cb.equal(root.get("genre"), genre));
            }
            if (language != null) {
                predicates.add(cb.equal(root.get("language"), language));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            } else {
                // By default, exclude ARCHIVED movies from public browsing
                predicates.add(cb.notEqual(root.get("status"), MovieStatus.ARCHIVED));
            }
            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("movieName")), pattern));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return movieRepository.findAll(spec, pageable).map(MovieDto::from);
    }

    public Movie getMovieEntity(Integer movieId) {
        return movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movieId));
    }
}
