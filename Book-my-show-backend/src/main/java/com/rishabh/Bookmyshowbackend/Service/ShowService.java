package com.rishabh.Bookmyshowbackend.Service;

import com.rishabh.Bookmyshowbackend.DTOs.ShowByMovieDto;
import com.rishabh.Bookmyshowbackend.DTOs.ShowByTheaterDto;
import com.rishabh.Bookmyshowbackend.DTOs.ShowSeatDto;
import com.rishabh.Bookmyshowbackend.DTOs.ShowSeatMapDto;
import com.rishabh.Bookmyshowbackend.Enums.MovieStatus;
import com.rishabh.Bookmyshowbackend.Enums.SeatStatus;
import com.rishabh.Bookmyshowbackend.Enums.SeatType;
import com.rishabh.Bookmyshowbackend.Enums.ShowStatus;
import com.rishabh.Bookmyshowbackend.Exceptions.BusinessRuleException;
import com.rishabh.Bookmyshowbackend.Exceptions.DuplicateResourceException;
import com.rishabh.Bookmyshowbackend.Exceptions.ResourceNotFoundException;
import com.rishabh.Bookmyshowbackend.Exceptions.UnauthorizedActionException;
import com.rishabh.Bookmyshowbackend.Models.*;
import com.rishabh.Bookmyshowbackend.Repository.*;
import com.rishabh.Bookmyshowbackend.Requests.AddShowRequest;
import com.rishabh.Bookmyshowbackend.Security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShowService {

    private static final int CLEANUP_BUFFER_MINUTES = 15;

    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;
    private final TheaterSeatRepository theaterSeatRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;

    @Transactional
    public ShowByTheaterDto scheduleShow(AddShowRequest request) {
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + request.getMovieId()));

        if (movie.getStatus() == MovieStatus.ARCHIVED) {
            throw new BusinessRuleException("Cannot schedule a show for an archived movie");
        }

        Screen screen = screenRepository.findById(request.getScreenId())
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found with id: " + request.getScreenId()));

        verifyScreenOwnership(screen);

        List<TheaterSeat> theaterSeats = theaterSeatRepository
                .findByScreenScreenIdOrderByRowLabelAscSeatNumberAsc(screen.getScreenId());
        if (theaterSeats.isEmpty()) {
            throw new BusinessRuleException("Please configure the seat layout for this screen before scheduling a show");
        }

        LocalDateTime startAt = LocalDateTime.of(request.getShowDate(), request.getShowTime());
        if (!startAt.isAfter(LocalDateTime.now())) {
            throw new BusinessRuleException("Show date and time must be in the future");
        }

        LocalDateTime endAt = startAt.plusMinutes(movie.getDurationMinutes() + CLEANUP_BUFFER_MINUTES);

        if (showRepository.existsOverlappingShow(screen.getScreenId(), startAt, endAt)) {
            throw new DuplicateResourceException("Another show overlaps with this time slot on " + screen.getName());
        }

        Map<SeatType, BigDecimal> priceMap = validateAndBuildPriceMap(theaterSeats, request);

        Show show = Show.builder()
                .showDate(request.getShowDate())
                .showTime(request.getShowTime())
                .startAt(startAt)
                .endAt(endAt)
                .status(ShowStatus.SCHEDULED)
                .movie(movie)
                .screen(screen)
                .build();

        show = showRepository.save(show);

        Show finalShow = show;
        List<ShowSeat> showSeats = theaterSeats.stream()
                .map(ts -> ShowSeat.builder()
                        .seatNo(ts.getSeatNo())
                        .rowLabel(ts.getRowLabel())
                        .seatNumber(ts.getSeatNumber())
                        .seatType(ts.getSeatType())
                        .price(priceMap.get(ts.getSeatType()))
                        .status(SeatStatus.AVAILABLE)
                        .show(finalShow)
                        .build())
                .toList();

        showSeatRepository.saveAll(showSeats);

        return toShowByTheaterDto(show, showSeats, Instant.now());
    }

    @Transactional
    public void cancelShow(Integer showId) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found with id: " + showId));

        verifyScreenOwnership(show.getScreen());

        long bookedCount = showSeatRepository.countByShowShowIdAndStatus(showId, SeatStatus.BOOKED);
        if (bookedCount > 0) {
            throw new BusinessRuleException("Cannot cancel a show that already has booked tickets");
        }

        show.setStatus(ShowStatus.CANCELLED);
        showRepository.save(show);
    }

    @Transactional(readOnly = true)
    public List<ShowByTheaterDto> getAgentShows() {
        Integer agentId = SecurityUtils.getCurrentUserId();
        Instant now = Instant.now();
        return showRepository.findByTheaterOwner(agentId).stream()
                .map(show -> {
                    List<ShowSeat> seats = showSeatRepository.findByShowShowIdOrderByRowLabelAscSeatNumberAsc(show.getShowId());
                    return toShowByTheaterDto(show, seats, now);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ShowByMovieDto> getShowsByMovie(Integer movieId, String city, LocalDate showDate) {
        if (!movieRepository.existsById(movieId)) {
            throw new ResourceNotFoundException("Movie not found with id: " + movieId);
        }

        String normalizedCity = (city != null && !city.isBlank()) ? city.trim() : null;
        List<Show> shows = showRepository.findScheduledShowsByMovie(movieId, normalizedCity, showDate, LocalDateTime.now());
        Instant now = Instant.now();

        Map<Integer, List<Show>> byTheater = shows.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getScreen().getTheater().getTheaterId(),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<ShowByMovieDto> result = new ArrayList<>();
        for (List<Show> theaterShows : byTheater.values()) {
            Theater theater = theaterShows.get(0).getScreen().getTheater();
            List<ShowByMovieDto.ShowSlotDto> slots = theaterShows.stream().map(show -> {
                List<ShowSeat> seats = showSeatRepository.findByShowShowIdOrderByRowLabelAscSeatNumberAsc(show.getShowId());
                long available = seats.stream().filter(s -> s.isEffectivelyAvailable(now)).count();
                BigDecimal minPrice = seats.stream().map(ShowSeat::getPrice).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);

                return ShowByMovieDto.ShowSlotDto.builder()
                        .showId(show.getShowId())
                        .screenId(show.getScreen().getScreenId())
                        .screenName(show.getScreen().getName())
                        .showDate(show.getShowDate())
                        .showTime(show.getShowTime())
                        .endTime(show.getEndAt().toLocalTime())
                        .status(show.getStatus())
                        .availableSeats(available)
                        .totalSeats(seats.size())
                        .minPrice(minPrice)
                        .build();
            }).toList();

            result.add(ShowByMovieDto.builder()
                    .theaterId(theater.getTheaterId())
                    .theaterName(theater.getTheaterName())
                    .theaterAddress(theater.getAddress())
                    .city(theater.getCity())
                    .shows(slots)
                    .build());
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<ShowByTheaterDto> getShowsByTheater(Integer theaterId, LocalDate showDate) {
        List<Show> shows = showRepository.findScheduledShowsByTheater(theaterId, showDate, LocalDateTime.now());
        Instant now = Instant.now();
        return shows.stream()
                .map(show -> {
                    List<ShowSeat> seats = showSeatRepository.findByShowShowIdOrderByRowLabelAscSeatNumberAsc(show.getShowId());
                    return toShowByTheaterDto(show, seats, now);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public ShowSeatMapDto getShowSeatMap(Integer showId) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found with id: " + showId));

        Instant now = Instant.now();
        List<ShowSeat> seats = showSeatRepository.findByShowShowIdOrderByRowLabelAscSeatNumberAsc(showId);

        Map<String, List<ShowSeatDto>> rows = seats.stream()
                .map(s -> ShowSeatDto.from(s, now))
                .collect(Collectors.groupingBy(
                        ShowSeatDto::getRowLabel,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        Screen screen = show.getScreen();
        Theater theater = screen.getTheater();
        Movie movie = show.getMovie();

        return ShowSeatMapDto.builder()
                .showId(show.getShowId())
                .movieId(movie.getMovieId())
                .movieName(movie.getMovieName())
                .durationMinutes(movie.getDurationMinutes())
                .theaterId(theater.getTheaterId())
                .theaterName(theater.getTheaterName())
                .theaterAddress(theater.getAddress())
                .city(theater.getCity())
                .screenId(screen.getScreenId())
                .screenName(screen.getName())
                .showDate(show.getShowDate())
                .showTime(show.getShowTime())
                .rows(rows)
                .build();
    }

    private Map<SeatType, BigDecimal> validateAndBuildPriceMap(List<TheaterSeat> theaterSeats, AddShowRequest request) {
        Set<SeatType> presentTypes = theaterSeats.stream().map(TheaterSeat::getSeatType).collect(Collectors.toSet());
        Map<SeatType, BigDecimal> prices = new EnumMap<>(SeatType.class);

        if (presentTypes.contains(SeatType.CLASSIC)) {
            if (request.getPriceClassic() == null) {
                throw new BusinessRuleException("Price for CLASSIC seats is required for this screen");
            }
            prices.put(SeatType.CLASSIC, request.getPriceClassic());
        }
        if (presentTypes.contains(SeatType.PREMIUM)) {
            if (request.getPricePremium() == null) {
                throw new BusinessRuleException("Price for PREMIUM seats is required for this screen");
            }
            prices.put(SeatType.PREMIUM, request.getPricePremium());
        }
        if (presentTypes.contains(SeatType.RECLINER)) {
            if (request.getPriceRecliner() == null) {
                throw new BusinessRuleException("Price for RECLINER seats is required for this screen");
            }
            prices.put(SeatType.RECLINER, request.getPriceRecliner());
        }
        return prices;
    }

    private void verifyScreenOwnership(Screen screen) {
        Integer currentUserId = SecurityUtils.getCurrentUserId();
        Integer ownerId = screen.getTheater().getOwner() != null ? screen.getTheater().getOwner().getUserId() : null;
        if (!currentUserId.equals(ownerId)) {
            throw new UnauthorizedActionException("You do not own this theater screen");
        }
    }

    private ShowByTheaterDto toShowByTheaterDto(Show show, List<ShowSeat> seats, Instant now) {
        long available = seats.stream().filter(s -> s.isEffectivelyAvailable(now)).count();
        BigDecimal minPrice = seats.stream().map(ShowSeat::getPrice).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        Movie movie = show.getMovie();
        Screen screen = show.getScreen();
        Theater theater = screen.getTheater();

        return ShowByTheaterDto.builder()
                .showId(show.getShowId())
                .movieId(movie.getMovieId())
                .movieName(movie.getMovieName())
                .posterUrl(movie.getPosterUrl())
                .durationMinutes(movie.getDurationMinutes())
                .screenId(screen.getScreenId())
                .screenName(screen.getName())
                .theaterId(theater.getTheaterId())
                .theaterName(theater.getTheaterName())
                .city(theater.getCity())
                .showDate(show.getShowDate())
                .showTime(show.getShowTime())
                .endTime(show.getEndAt().toLocalTime())
                .status(show.getStatus())
                .availableSeats(available)
                .totalSeats(seats.size())
                .minPrice(minPrice)
                .build();
    }
}
