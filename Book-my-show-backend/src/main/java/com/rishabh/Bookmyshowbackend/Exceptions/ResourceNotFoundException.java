package com.rishabh.Bookmyshowbackend.Exceptions;

/**
 * Thrown when a requested domain entity (Movie, Theater, Screen, Show, Ticket, User) does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
