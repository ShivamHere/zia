package com.teamified.zia.controller;

import com.teamified.zia.objects.WeatherResponse;
import com.teamified.zia.service.WeatherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class WeatherControllerTest {

    private WeatherService weatherService;
    private WeatherController controller;

    @BeforeEach
    void setUp() {
        weatherService = mock(WeatherService.class);
        controller = new WeatherController();
        ReflectionTestUtils.setField(controller, "weatherService", weatherService);
    }

    @Test
    void returnsOkWithServiceResponse() {
        WeatherResponse expected = new WeatherResponse(8, 22);
        when(weatherService.getWeather("Delhi")).thenReturn(expected);

        ResponseEntity<WeatherResponse> response = controller.getWeather("Delhi");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expected, response.getBody());
    }

    @Test
    void passesCityThroughToService() {
        WeatherResponse expected = new WeatherResponse(1, 2);
        when(weatherService.getWeather("Melbourne")).thenReturn(expected);

        ResponseEntity<WeatherResponse> response = controller.getWeather("Melbourne");

        assertSame(expected, response.getBody());
    }
}
