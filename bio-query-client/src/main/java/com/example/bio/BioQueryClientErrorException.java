package com.example.bio;

/**
 * 4xx client error from the bio downstream — a permanent problem with this request, not a downstream
 * outage. The consumer's circuit breaker should NOT record this (configure it out via
 * resilience4j record-exceptions / ignore-exceptions).
 */
public class BioQueryClientErrorException extends RuntimeException {
    private final int status;

    public BioQueryClientErrorException(int status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
