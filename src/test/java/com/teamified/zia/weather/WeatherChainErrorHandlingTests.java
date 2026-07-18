package com.teamified.zia.weather;

import com.teamified.zia.exception.WeatherUnavailableException;
import com.teamified.zia.objects.WeatherResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WeatherChainErrorHandlingTests {

    /** A handler that always fails and simply delegates to the next in the chain. */
    private static class FailingHandler extends WeatherHandler {
        @Override
        public WeatherResponse getWeather(String city) {
            return delegateToNext(city);
        }
    }

    /** A handler that always succeeds. */
    private static class SucceedingHandler extends WeatherHandler {
        private final WeatherResponse response;

        SucceedingHandler(WeatherResponse response) {
            this.response = response;
        }

        @Override
        public WeatherResponse getWeather(String city) {
            return response;
        }
    }

    @Test
    void failureAtEndOfChainPropagatesInsteadOfReturningNull() {
        WeatherHandler chain = new FailingHandler();
        // No next handler set -> the failure must surface, not become null.
        assertThrows(WeatherUnavailableException.class, () -> chain.getWeather("Melbourne"));
    }

    @Test
    void failingProviderFallsThroughToSucceedingProvider() {
        FailingHandler first = new FailingHandler();
        WeatherResponse expected = new WeatherResponse(10, 20);
        first.setNext(new SucceedingHandler(expected));

        assertSame(expected, first.getWeather("Melbourne"));
    }

    @Test
    void staleCacheHandlerThrowsWhenNoCachedDataAvailable() {
        StaleCacheHandler handler = new StaleCacheHandler();
        WeatherUnavailableException ex = assertThrows(
                WeatherUnavailableException.class,
                () -> handler.getWeather("Nowhere"));
        assertEquals("Weather data is currently unavailable for city: Nowhere", ex.getMessage());
    }
}
