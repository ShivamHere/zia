package com.teamified.zia.exception;

/**
 * Thrown when no weather provider in the chain could serve a request and no
 * cached data is available to fall back on.
 */
public class WeatherUnavailableException extends RuntimeException {
    public WeatherUnavailableException(String message) {
        super(message);
    }
}
