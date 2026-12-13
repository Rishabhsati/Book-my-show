package com.rishabh.Bookmyshowbackend.Exceptions;

/**
 * Thrown when creating/updating a resource violates uniqueness or conflicts with existing state
 * (e.g., duplicate email/movie or overlapping showtime on the same screen).
 */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
