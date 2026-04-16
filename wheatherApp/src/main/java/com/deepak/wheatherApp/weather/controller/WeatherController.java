package com.deepak.wheatherApp.weather.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.deepak.wheatherApp.weather.model.WeatherForecastResponse;
import com.deepak.wheatherApp.weather.service.WeatherService;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

	private final WeatherService weatherService;
	private final int defaultDays;

	public WeatherController(WeatherService weatherService, @Value("${weather.default-days:3}") int defaultDays) {
		this.weatherService = weatherService;
		this.defaultDays = defaultDays;
	}

	@GetMapping("/forecast")
	public WeatherForecastResponse getForecast(
			@RequestParam String city,
			@RequestParam(required = false) Integer days) {
		return weatherService.getForecast(city, days == null ? defaultDays : days);
	}
}
