package com.teamified.zia.weather;

import com.teamified.zia.exception.WeatherUnavailableException;
import com.teamified.zia.objects.WeatherResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StaleCacheHandler extends WeatherHandler{

    @Override
    public WeatherResponse getWeather(String city) {
        WeatherResponse cached = WeatherCachingHandler.getCachedResponse();
        if (cached == null) {
            log.warn("All weather providers failed and no cached data is available for city '{}'", city);
            throw new WeatherUnavailableException(
                    "Weather data is currently unavailable for city: " + city);
        }
        log.info("Serving stale cached weather data for city '{}'", city);
        return cached;
    }
}
