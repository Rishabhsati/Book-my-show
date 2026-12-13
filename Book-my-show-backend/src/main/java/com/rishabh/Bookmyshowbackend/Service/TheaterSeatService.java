package com.rishabh.Bookmyshowbackend.Service;

import com.rishabh.Bookmyshowbackend.DTOs.TheaterSeatDto;
import com.rishabh.Bookmyshowbackend.Enums.SeatType;
import com.rishabh.Bookmyshowbackend.Exceptions.BusinessRuleException;
import com.rishabh.Bookmyshowbackend.Exceptions.ResourceNotFoundException;
import com.rishabh.Bookmyshowbackend.Exceptions.UnauthorizedActionException;
import com.rishabh.Bookmyshowbackend.Models.Screen;
import com.rishabh.Bookmyshowbackend.Models.TheaterSeat;
import com.rishabh.Bookmyshowbackend.Repository.ScreenRepository;
import com.rishabh.Bookmyshowbackend.Repository.ShowRepository;
import com.rishabh.Bookmyshowbackend.Repository.TheaterSeatRepository;
import com.rishabh.Bookmyshowbackend.Requests.AddTheaterSeatsRequest;
import com.rishabh.Bookmyshowbackend.Security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TheaterSeatService {

    private final ScreenRepository screenRepository;
    private final TheaterSeatRepository theaterSeatRepository;
    private final ShowRepository showRepository;

    @Transactional
    public List<TheaterSeatDto> configureScreenSeats(Integer screenId, AddTheaterSeatsRequest request) {
        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found with id: " + screenId));

        verifyScreenOwnership(screen);

        int totalRows = request.getClassicRows() + request.getPremiumRows() + request.getReclinerRows();
        if (totalRows <= 0) {
            throw new BusinessRuleException("At least one seat row must be configured");
        }
        if (totalRows > 26) {
            throw new BusinessRuleException("Total rows per screen cannot exceed 26 (A-Z)");
        }
        if (showRepository.existsByScreenScreenId(screenId)) {
            throw new BusinessRuleException("Cannot reconfigure seats for a screen that already has shows");
        }

        // Replace existing layout atomically
        if (theaterSeatRepository.existsByScreenScreenId(screenId)) {
            theaterSeatRepository.deleteByScreenScreenId(screenId);
            theaterSeatRepository.flush();
        }

        List<TheaterSeat> seats = new ArrayList<>();
        int rowIndex = 0;

        rowIndex = appendRows(seats, screen, rowIndex, request.getClassicRows(), request.getSeatsPerRow(), SeatType.CLASSIC);
        rowIndex = appendRows(seats, screen, rowIndex, request.getPremiumRows(), request.getSeatsPerRow(), SeatType.PREMIUM);
        appendRows(seats, screen, rowIndex, request.getReclinerRows(), request.getSeatsPerRow(), SeatType.RECLINER);

        List<TheaterSeat> saved = theaterSeatRepository.saveAll(seats);
        screen.setTotalSeats(saved.size());
        screenRepository.save(screen);

        return saved.stream().map(TheaterSeatDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<TheaterSeatDto> getScreenSeats(Integer screenId) {
        if (!screenRepository.existsById(screenId)) {
            throw new ResourceNotFoundException("Screen not found with id: " + screenId);
        }
        return theaterSeatRepository.findByScreenScreenIdOrderByRowLabelAscSeatNumberAsc(screenId)
                .stream()
                .map(TheaterSeatDto::from)
                .toList();
    }

    private int appendRows(
            List<TheaterSeat> target,
            Screen screen,
            int startingRowIndex,
            int rowCount,
            int seatsPerRow,
            SeatType seatType) {
        int currentRow = startingRowIndex;
        for (int r = 0; r < rowCount; r++) {
            String rowLabel = String.valueOf((char) ('A' + currentRow));
            for (int col = 1; col <= seatsPerRow; col++) {
                target.add(TheaterSeat.builder()
                        .seatNo(rowLabel + col)
                        .rowLabel(rowLabel)
                        .seatNumber(col)
                        .seatType(seatType)
                        .screen(screen)
                        .build());
            }
            currentRow++;
        }
        return currentRow;
    }

    private void verifyScreenOwnership(Screen screen) {
        Integer currentUserId = SecurityUtils.getCurrentUserId();
        Integer ownerId = screen.getTheater().getOwner() != null ? screen.getTheater().getOwner().getUserId() : null;
        if (!currentUserId.equals(ownerId)) {
            throw new UnauthorizedActionException("You do not own this theater screen");
        }
    }
}
