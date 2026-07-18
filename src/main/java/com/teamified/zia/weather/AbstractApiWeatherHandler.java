package com.teamified.zia.weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.teamified.zia.objects.WeatherResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

/**
 * Base class for weather handlers that fetch data from an external HTTP API.
 * <p>
 * Encapsulates the shared flow of building a request URL, performing the GET
 * call, and falling back to the next handler in the chain on any error.
 * Subclasses only provide the provider-specific URL and response parsing.
 */
public abstract class AbstractApiWeatherHandler extends WeatherHandler {

    @Autowired
    protected RestTemplate restTemplate;

    @Override
    public WeatherResponse getWeather(String city) {
        try {
            JsonNode root = fetch(buildUrl(city));
            assert root != null;
            return parse(root);
        } catch (Exception e) {
            return fallback(city);
        }
    }

    protected JsonNode fetch(String url) {
        ResponseEntity<JsonNode> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                JsonNode.class
        );
        return response.getBody();
    }

    /** Builds the provider-specific request URL for the given city. */
    protected abstract String buildUrl(String city);

    /** Extracts a {@link WeatherResponse} from the provider's JSON payload. */
    protected abstract WeatherResponse parse(JsonNode root);
}
