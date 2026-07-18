package com.teamified.zia.controller;

import com.teamified.zia.objects.WeatherResponse;
import com.teamified.zia.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.regex.Pattern;

@RestController
@RequestMapping("/v1/weather")
public class WeatherController {

    private static final Pattern VALID_CITY = Pattern.compile("^[\\p{L} .,'\\-]{1,100}$");

    @Autowired
    WeatherService weatherService;

    @GetMapping
    public ResponseEntity<WeatherResponse> getWeather(@RequestParam(defaultValue = "Melbourne") String city){
        if (!VALID_CITY.matcher(city).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid city name");
        }
        WeatherResponse response =  weatherService.getWeather(city);
        return ResponseEntity.ok(response);
    }
}
