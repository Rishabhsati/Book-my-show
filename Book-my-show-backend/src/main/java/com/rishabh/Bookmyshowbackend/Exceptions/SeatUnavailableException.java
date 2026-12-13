package com.rishabh.Bookmyshowbackend.Exceptions;

/**
 * Thrown when one or more requested seats are already booked, locked, or do not exist for the show.
 * Extends RuntimeException so @Transactional automatically rolls back on failure.
 */
public class SeatUnavailableException extends RuntimeException {
    public SeatUnavailableException(String message) {
        super(message);
    }
}
