package com.teamified.zia.weather;

import com.teamified.zia.objects.WeatherResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class StaleCacheHandlerTest {

    private final StaleCacheHandler handler = new StaleCacheHandler();

    @AfterEach
    void resetCache() {
        ReflectionTestUtils.setField(WeatherCachingHandler.class, "cachedResponse", null);
    }

    @Test
    void returnsCurrentlyCachedResponse() {
        WeatherResponse cached = new WeatherResponse(4, 12);
        ReflectionTestUtils.setField(WeatherCachingHandler.class, "cachedResponse", cached);

        assertSame(cached, handler.getWeather("Delhi"));
    }

    @Test
    void returnsNullWhenNothingCached() {
        ReflectionTestUtils.setField(WeatherCachingHandler.class, "cachedResponse", null);

        assertNull(handler.getWeather("Delhi"));
    }
}
