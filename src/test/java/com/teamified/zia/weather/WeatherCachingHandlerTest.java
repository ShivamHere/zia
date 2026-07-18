package com.teamified.zia.weather;

import com.teamified.zia.objects.WeatherResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class WeatherCachingHandlerTest {

    private WeatherCachingHandler handler;

    @BeforeEach
    void setUp() {
        handler = new WeatherCachingHandler();
        // Reset the static cache so tests are independent of ordering.
        ReflectionTestUtils.setField(WeatherCachingHandler.class, "cachedResponse", null);
        ReflectionTestUtils.setField(WeatherCachingHandler.class, "cachedAt", 0L);
    }

    private static class CountingHandler extends WeatherHandler {
        int calls = 0;
        WeatherResponse response;

        CountingHandler(WeatherResponse response) {
            this.response = response;
        }

        @Override
        public WeatherResponse getWeather(String city) {
            calls++;
            return response;
        }
    }

    @Test
    void delegatesToNextWhenCacheEmptyAndStoresResult() {
        WeatherResponse fresh = new WeatherResponse(5, 15);
        CountingHandler next = new CountingHandler(fresh);
        handler.setNext(next);

        WeatherResponse result = handler.getWeather("Delhi");

        assertSame(fresh, result);
        assertEquals(1, next.calls);
        assertSame(fresh, WeatherCachingHandler.getCachedResponse());
    }

    @Test
    void returnsCachedResponseWithoutCallingNextWhenFresh() {
        WeatherResponse fresh = new WeatherResponse(5, 15);
        CountingHandler next = new CountingHandler(fresh);
        handler.setNext(next);

        handler.getWeather("Delhi");
        WeatherResponse second = handler.getWeather("Delhi");

        assertSame(fresh, second);
        assertEquals(1, next.calls, "next should not be called again while cache is fresh");
    }

    @Test
    void refetchesWhenCacheExpired() {
        WeatherResponse first = new WeatherResponse(1, 1);
        WeatherResponse second = new WeatherResponse(2, 2);
        CountingHandler next = new CountingHandler(first);
        handler.setNext(next);

        handler.getWeather("Delhi");
        // Age the cache beyond the 3000ms TTL.
        ReflectionTestUtils.setField(WeatherCachingHandler.class, "cachedAt",
                System.currentTimeMillis() - 5000);
        next.response = second;

        WeatherResponse result = handler.getWeather("Delhi");

        assertSame(second, result);
        assertEquals(2, next.calls);
    }
}
