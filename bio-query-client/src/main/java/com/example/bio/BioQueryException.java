package com.example.bio;

/**
 * Server-side or transport failure talking to the bio downstream (5xx response, network, timeout,
 * parse error). This is the exception the consumer's circuit breaker should record.
 */
public class BioQueryException extends RuntimeException {
    public BioQueryException(String message, Throwable cause) {
        super(message, cause);
    }
}
