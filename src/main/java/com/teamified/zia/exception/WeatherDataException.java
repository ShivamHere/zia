package com.teamified.zia.exception;

/**
 * Thrown when a provider responds but its payload is missing, malformed, or
 * signals an application-level error. Handlers catch this locally and fall
 * through to the next provider in the chain.
 */
public class WeatherDataException extends RuntimeException {
    public WeatherDataException(String message) {
        super(message);
    }
}
