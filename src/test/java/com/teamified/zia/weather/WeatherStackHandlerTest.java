package com.teamified.zia.weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.teamified.zia.objects.WeatherResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WeatherStackHandlerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private RestTemplate restTemplate;
    private WeatherStackHandler handler;

    @BeforeEach
    void setUp() {
        restTemplate = mock(RestTemplate.class);
        handler = new WeatherStackHandler();
        ReflectionTestUtils.setField(handler, "restTemplate", restTemplate);
        ReflectionTestUtils.setField(handler, "apiKey", "ws-key");
    }

    private ResponseEntity<JsonNode> body(String json) throws Exception {
        JsonNode node = objectMapper.readTree(json);
        return new ResponseEntity<>(node, HttpStatus.OK);
    }

    @Test
    void parsesTemperatureAndWindFromCurrentNode() throws Exception {
        when(restTemplate.exchange(any(String.class), eq(HttpMethod.GET), eq(null), eq(JsonNode.class)))
                .thenReturn(body("{\"current\":{\"temperature\":18,\"wind_speed\":6}}"));

        WeatherResponse result = handler.getWeather("Delhi");

        // temperature/wind_speed are passed positionally to
        // WeatherResponse(windSpeed, temperatureDegrees).
        assertEquals(18, result.getWindSpeed());
        assertEquals(6, result.getTemperatureDegrees());
    }

    @Test
    void buildsRequestUrlWithCityAndAccessKey() throws Exception {
        when(restTemplate.exchange(any(String.class), eq(HttpMethod.GET), eq(null), eq(JsonNode.class)))
                .thenReturn(body("{\"current\":{\"temperature\":1,\"wind_speed\":2}}"));

        handler.getWeather("Sydney");

        ArgumentCaptor<String> url = ArgumentCaptor.forClass(String.class);
        verify(restTemplate).exchange(url.capture(), eq(HttpMethod.GET), eq(null), eq(JsonNode.class));
        assertTrue(url.getValue().contains("query=Sydney"));
        assertTrue(url.getValue().contains("access_key=ws-key"));
    }

    @Test
    void fallsBackToNextHandlerOnException() {
        when(restTemplate.exchange(any(String.class), eq(HttpMethod.GET), eq(null), eq(JsonNode.class)))
                .thenThrow(new RestClientException("boom"));
        WeatherResponse fallback = new WeatherResponse(9, 9);
        handler.setNext(new StubHandler(fallback));

        assertSame(fallback, handler.getWeather("Delhi"));
    }

    @Test
    void returnsNullOnExceptionWhenNoNextHandler() {
        when(restTemplate.exchange(any(String.class), eq(HttpMethod.GET), eq(null), eq(JsonNode.class)))
                .thenThrow(new RestClientException("boom"));

        assertNull(handler.getWeather("Delhi"));
    }

    private static class StubHandler extends WeatherHandler {
        private final WeatherResponse response;

        StubHandler(WeatherResponse response) {
            this.response = response;
        }

        @Override
        public WeatherResponse getWeather(String city) {
            return response;
        }
    }
}
