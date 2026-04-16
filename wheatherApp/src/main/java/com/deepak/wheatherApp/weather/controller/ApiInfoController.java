package com.deepak.wheatherApp.weather.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApiInfoController {

	@GetMapping("/api")
	public Map<String, String> apiInfo() {
		return Map.of(
				"message", "Weather API is running.",
				"forecastEndpoint", "/api/weather/forecast?city=Delhi&days=3",
				"ui", "/");
	}
}
