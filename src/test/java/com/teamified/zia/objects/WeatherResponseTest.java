package com.teamified.zia.objects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WeatherResponseTest {

    @Test
    void constructorAssignsFieldsInDeclaredOrder() {
        // @AllArgsConstructor generates (windSpeed, temperatureDegrees) in field order.
        WeatherResponse response = new WeatherResponse(10, 25);

        assertEquals(10, response.getWindSpeed());
        assertEquals(25, response.getTemperatureDegrees());
    }

    @Test
    void gettersReturnAssignedValues() {
        WeatherResponse response = new WeatherResponse(0, -7);

        assertEquals(0, response.getWindSpeed());
        assertEquals(-7, response.getTemperatureDegrees());
    }
}
