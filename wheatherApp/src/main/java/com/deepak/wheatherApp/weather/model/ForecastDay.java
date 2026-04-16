package com.deepak.wheatherApp.weather.model;

public record ForecastDay(
		String date,
		double minTemperatureCelsius,
		double maxTemperatureCelsius,
		int weatherCode) {
}
