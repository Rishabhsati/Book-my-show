package com.rishabh.Bookmyshowbackend.Exceptions;

/**
 * Thrown when a domain invariant or business rule is violated (e.g., invalid coupon, expired lock,
 * cancellation past cutoff time, or scheduling a show in the past).
 */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
