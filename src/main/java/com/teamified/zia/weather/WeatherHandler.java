package com.teamified.zia.weather;

import com.teamified.zia.exception.WeatherUnavailableException;
import com.teamified.zia.objects.WeatherResponse;

public abstract class WeatherHandler {
    protected WeatherHandler next;

    public void setNext(WeatherHandler next) {
        this.next = next;
    }

    public abstract WeatherResponse getWeather(String city);

    /**
     * Delegates to the next handler in the chain. If this handler is the last
     * one, the failure is propagated instead of being silently turned into a
     * {@code null} result.
     */
    protected WeatherResponse delegateToNext(String city) {
        if (next == null) {
            throw new WeatherUnavailableException(
                    "Weather data is currently unavailable for city: " + city);
        }
        return next.getWeather(city);
    }
}
