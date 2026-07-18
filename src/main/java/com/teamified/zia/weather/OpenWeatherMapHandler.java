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
public class OpenWeatherMapHandler extends WeatherHandler{

    @Value("${api.key.ow}")
    private String apiKey;

    @Autowired
    RestTemplate restTemplate;

    @Override
    public WeatherResponse getWeather(String city) {
        try{
            String url = "https://api.openweathermap.org/data/2.5/weather?q="+
                    city+"&appid="+apiKey+"&units=metric";
            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    JsonNode.class
            );

            JsonNode root = response.getBody();
            if (root == null) {
                throw new WeatherDataException("OpenWeatherMap returned an empty response body");
            }

            JsonNode main = root.get("main");
            JsonNode wind = root.get("wind");
            if (main == null || main.get("temp") == null || wind == null || wind.get("speed") == null) {
                throw new WeatherDataException(
                        "OpenWeatherMap response missing expected fields for city '" + city + "': " + root);
            }

            int temperature = main.get("temp").asInt();
            int windSpeed = wind.get("speed").asInt();

            return new WeatherResponse(temperature, windSpeed);
        } catch (Exception e) {
            log.warn("OpenWeatherMap lookup failed for city '{}': {}. Falling back to next provider.",
                    city, e.getMessage());
            return delegateToNext(city);
        }
    }
}
