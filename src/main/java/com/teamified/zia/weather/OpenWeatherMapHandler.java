package com.teamified.zia.weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.teamified.zia.objects.WeatherResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OpenWeatherMapHandler extends AbstractApiWeatherHandler {

    @Value("${api.key.ow}")
    private String apiKey;

    @Override
    protected String buildUrl(String city) {
        return "https://api.openweathermap.org/data/2.5/weather?q=" +
                city + "&appid=" + apiKey + "&units=metric";
    }

    @Override
    protected WeatherResponse parse(JsonNode root) {
        JsonNode main = root.get("main"), wind = root.get("wind");

        int temperature = main.get("temp").asInt();
        int windSpeed = wind.get("speed").asInt();

        return new WeatherResponse(temperature, windSpeed);
    }
}
