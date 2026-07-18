package com.teamified.zia.weather;

import com.teamified.zia.objects.WeatherResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class WeatherHandlerTest {

    private static class RecordingHandler extends WeatherHandler {
        WeatherResponse response;
        String lastCity;

        RecordingHandler(WeatherResponse response) {
            this.response = response;
        }

        @Override
        public WeatherResponse getWeather(String city) {
            this.lastCity = city;
            return response;
        }

        WeatherHandler exposedNext() {
            return next;
        }
    }

    @Test
    void setNextStoresReferenceInProtectedField() {
        RecordingHandler first = new RecordingHandler(null);
        RecordingHandler second = new RecordingHandler(null);

        first.setNext(second);

        assertSame(second, first.exposedNext());
    }

    @Test
    void concreteImplementationReturnsItsResponse() {
        WeatherResponse expected = new WeatherResponse(3, 20);
        RecordingHandler handler = new RecordingHandler(expected);

        WeatherResponse result = handler.getWeather("Delhi");

        assertSame(expected, result);
        assertNull(handler.exposedNext());
    }
}
