package com.rishabh.Bookmyshowbackend.Exceptions;

/**
 * Thrown when an authenticated user attempts to act on a resource they do not own or lack permission for.
 */
public class UnauthorizedActionException extends RuntimeException {
    public UnauthorizedActionException(String message) {
        super(message);
    }
}
