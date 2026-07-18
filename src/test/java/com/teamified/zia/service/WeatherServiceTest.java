package com.teamified.zia.service;

import com.teamified.zia.objects.WeatherResponse;
import com.teamified.zia.weather.WeatherHandler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WeatherServiceTest {

    @Test
    void delegatesToEntryPointHandler() {
        WeatherHandler entryPoint = mock(WeatherHandler.class);
        WeatherResponse expected = new WeatherResponse(7, 21);
        when(entryPoint.getWeather("Delhi")).thenReturn(expected);
        WeatherService service = new WeatherService(entryPoint);

        WeatherResponse result = service.getWeather("Delhi");

        assertSame(expected, result);
        verify(entryPoint).getWeather(eq("Delhi"));
    }
}
