package com.example.social;

/**
 * Wraps a failure from the generated social client. The underlying
 * {@code com.example.social.invoker.ApiException} is preserved as the cause so the consumer-side
 * circuit breaker classifier can unwrap it and decide (by HTTP status) whether to record it.
 */
public class SocialException extends RuntimeException {
    public SocialException(String message, Throwable cause) {
        super(message, cause);
    }
}
