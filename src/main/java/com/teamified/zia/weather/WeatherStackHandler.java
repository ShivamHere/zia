package com.teamified.zia.weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.teamified.zia.exception.WeatherDataException;
import com.teamified.zia.objects.WeatherResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
public class WeatherStackHandler extends WeatherHandler {

    @Autowired
    RestTemplate restTemplate;

    @Value("${api.key.ws}")
    private String apiKey;

    @Override
    public WeatherResponse getWeather(String city) {
        try {
            // Call WeatherStack API
            String url = "http://api.weatherstack.com/current?access_key="+
                    apiKey+"&query=" + city;

            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    JsonNode.class
            );

            JsonNode root = response.getBody();
            if (root == null) {
                throw new WeatherDataException("WeatherStack returned an empty response body");
            }

            // WeatherStack signals failures with HTTP 200 and an "error" object.
            JsonNode error = root.get("error");
            if (error != null) {
                throw new WeatherDataException(
                        "WeatherStack returned an error for city '" + city + "': " + error);
            }

            JsonNode current = root.get("current");
            if (current == null || current.get("temperature") == null || current.get("wind_speed") == null) {
                throw new WeatherDataException(
                        "WeatherStack response missing expected fields for city '" + city + "': " + root);
            }

            int temperature = current.get("temperature").asInt();
            int windSpeed = current.get("wind_speed").asInt();

            return new WeatherResponse(temperature, windSpeed);
        } catch (Exception e) {
            log.warn("WeatherStack lookup failed for city '{}': {}. Falling back to next provider.",
                    city, e.getMessage());
            return delegateToNext(city);
        }
    }
}
