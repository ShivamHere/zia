package com.teamified.zia.weather;

import com.teamified.zia.objects.WeatherResponse;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class WeatherCachingHandler extends WeatherHandler {
    @Getter
    private static WeatherResponse cachedResponse;
    private static long cachedAt;

    @Override
    public WeatherResponse getWeather(String city) {
        long now = System.currentTimeMillis();

        if (cachedResponse != null && now - cachedAt <= 3000) {
            log.debug("Returning weather for '{}' from cache", city);
            return cachedResponse;
        }

        WeatherResponse response = delegateToNext(city);
        if (response != null) {
            cachedResponse = response;
            cachedAt = now;
        }
        return response;
    }
}
