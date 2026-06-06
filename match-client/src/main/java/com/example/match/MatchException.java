package com.example.match;

/**
 * Wraps a failure from the generated match client. The underlying
 * {@code com.example.match.invoker.ApiException} is preserved as the cause so the consumer-side
 * circuit breaker classifier can unwrap it and decide (by HTTP status) whether to record it.
 */
public class MatchException extends RuntimeException {
    public MatchException(String message, Throwable cause) {
        super(message, cause);
    }
}
