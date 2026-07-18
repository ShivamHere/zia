package com.teamified.zia.weather;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertSame;

class WeatherChainConfigTest {

    @Test
    void wiresHandlersInCachingStackOpenWeatherStaleOrder() {
        WeatherCachingHandler caching = new WeatherCachingHandler();
        WeatherStackHandler weatherStack = new WeatherStackHandler();
        OpenWeatherMapHandler openWeather = new OpenWeatherMapHandler();
        StaleCacheHandler stale = new StaleCacheHandler();

        WeatherHandler top = new WeatherChainConfig()
                .weatherHandler(caching, weatherStack, openWeather, stale);

        assertSame(caching, top);
        assertSame(weatherStack, ReflectionTestUtils.getField(caching, "next"));
        assertSame(openWeather, ReflectionTestUtils.getField(weatherStack, "next"));
        assertSame(stale, ReflectionTestUtils.getField(openWeather, "next"));
    }

    @Test
    void staleHandlerIsTerminalWithNoNext() {
        StaleCacheHandler stale = new StaleCacheHandler();
        new WeatherChainConfig().weatherHandler(
                new WeatherCachingHandler(), new WeatherStackHandler(),
                new OpenWeatherMapHandler(), stale);

        org.junit.jupiter.api.Assertions.assertNull(ReflectionTestUtils.getField(stale, "next"));
    }
}
