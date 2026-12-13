package com.rishabh.Bookmyshowbackend.Service;

import com.rishabh.Bookmyshowbackend.DTOs.ScreenDto;
import com.rishabh.Bookmyshowbackend.DTOs.TheaterDto;
import com.rishabh.Bookmyshowbackend.Enums.TheaterStatus;
import com.rishabh.Bookmyshowbackend.Exceptions.DuplicateResourceException;
import com.rishabh.Bookmyshowbackend.Exceptions.ResourceNotFoundException;
import com.rishabh.Bookmyshowbackend.Exceptions.UnauthorizedActionException;
import com.rishabh.Bookmyshowbackend.Models.Screen;
import com.rishabh.Bookmyshowbackend.Models.Theater;
import com.rishabh.Bookmyshowbackend.Models.User;
import com.rishabh.Bookmyshowbackend.Repository.ScreenRepository;
import com.rishabh.Bookmyshowbackend.Repository.TheaterRepository;
import com.rishabh.Bookmyshowbackend.Repository.UserRepository;
import com.rishabh.Bookmyshowbackend.Requests.AddScreenRequest;
import com.rishabh.Bookmyshowbackend.Requests.AddTheaterRequest;
import com.rishabh.Bookmyshowbackend.Security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TheaterService {

    private final TheaterRepository theaterRepository;
    private final ScreenRepository screenRepository;
    private final UserRepository userRepository;
    private final TheaterSeatService theaterSeatService;

    @Transactional
    public TheaterDto createTheater(AddTheaterRequest request) {
        Integer agentId = SecurityUtils.getCurrentUserId();
        User owner = userRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent user not found"));

        Theater theater = Theater.builder()
                .theaterName(request.getName().trim())
                .city(request.getCity().trim())
                .address(request.getAddress().trim())
                .status(TheaterStatus.ACTIVE)
                .owner(owner)
                .build();

        return TheaterDto.from(theaterRepository.save(theater));
    }

    @Transactional(readOnly = true)
    public List<TheaterDto> getMyTheaters() {
        Integer agentId = SecurityUtils.getCurrentUserId();
        return theaterRepository.findByOwnerUserId(agentId).stream()
                .map(TheaterDto::from)
                .toList();
    }

    @Transactional
    public ScreenDto addScreenToTheater(Integer theaterId, AddScreenRequest request) {
        Theater theater = getTheaterEntity(theaterId);
        verifyOwnership(theater);

        String screenName = request.getName().trim();
        if (screenRepository.existsByTheaterTheaterIdAndNameIgnoreCase(theaterId, screenName)) {
            throw new DuplicateResourceException("Screen '" + screenName + "' already exists in this theater");
        }

        Screen screen = Screen.builder()
                .name(screenName)
                .totalSeats(0)
                .theater(theater)
                .build();

        screen = screenRepository.save(screen);

        if (request.getSeatLayout() != null) {
            theaterSeatService.configureScreenSeats(screen.getScreenId(), request.getSeatLayout());
            screen = screenRepository.findById(screen.getScreenId()).orElse(screen);
        }

        return ScreenDto.from(screen);
    }

    @Transactional(readOnly = true)
    public List<TheaterDto> getPublicTheaters(String city) {
        List<Theater> theaters = (city != null && !city.isBlank())
                ? theaterRepository.findByCityIgnoreCaseAndStatus(city.trim(), TheaterStatus.ACTIVE)
                : theaterRepository.findByStatus(TheaterStatus.ACTIVE);
        return theaters.stream().map(TheaterDto::from).toList();
    }

    @Transactional(readOnly = true)
    public TheaterDto getTheater(Integer theaterId) {
        return TheaterDto.from(getTheaterEntity(theaterId));
    }

    @Transactional(readOnly = true)
    public List<String> getActiveCities() {
        return theaterRepository.findDistinctActiveCities();
    }

    public Theater getTheaterEntity(Integer theaterId) {
        return theaterRepository.findById(theaterId)
                .orElseThrow(() -> new ResourceNotFoundException("Theater not found with id: " + theaterId));
    }

    public void verifyOwnership(Theater theater) {
        Integer currentUserId = SecurityUtils.getCurrentUserId();
        Integer ownerId = theater.getOwner() != null ? theater.getOwner().getUserId() : null;
        if (!currentUserId.equals(ownerId)) {
            throw new UnauthorizedActionException("You do not have permission to manage this theater");
        }
    }
}
