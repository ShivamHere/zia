package com.teamified.zia.weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.teamified.zia.objects.WeatherResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class WeatherStackHandler extends AbstractApiWeatherHandler {

    @Value("${api.key.ws}")
    private String apiKey;

    @Override
    protected String buildUrl(String city) {
        return "http://api.weatherstack.com/current?access_key=" +
                apiKey + "&query=" + city;
    }

    @Override
    protected WeatherResponse parse(JsonNode root) {
        JsonNode current = root.get("current");

        int temperature = current.get("temperature").asInt();
        int windSpeed = current.get("wind_speed").asInt();

        return new WeatherResponse(temperature, windSpeed);
    }
}
