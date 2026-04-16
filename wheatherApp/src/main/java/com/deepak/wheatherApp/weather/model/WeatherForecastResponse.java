package com.deepak.wheatherApp.weather.model;

import java.util.List;

public record WeatherForecastResponse(
		String city,
		double latitude,
		double longitude,
		String timezone,
		List<ForecastDay> forecastDays) {
}
