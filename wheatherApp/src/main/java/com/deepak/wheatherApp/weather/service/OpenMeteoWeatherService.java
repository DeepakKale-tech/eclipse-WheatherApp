package com.deepak.wheatherApp.weather.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import com.deepak.wheatherApp.weather.model.ForecastDay;
import com.deepak.wheatherApp.weather.model.WeatherForecastResponse;
import tools.jackson.databind.JsonNode;

@Service
public class OpenMeteoWeatherService implements WeatherService {

	private final RestClient restClient;
	private final String geocodingBaseUrl;
	private final String forecastBaseUrl;
	private final int maxDays;

	public OpenMeteoWeatherService(
			@Value("${weather.open-meteo.geocoding-base-url:https://geocoding-api.open-meteo.com/v1/search}") String geocodingBaseUrl,
			@Value("${weather.open-meteo.forecast-base-url:https://api.open-meteo.com/v1/forecast}") String forecastBaseUrl,
			@Value("${weather.max-days:7}") int maxDays) {
		this.restClient = RestClient.builder().build();
		this.geocodingBaseUrl = geocodingBaseUrl;
		this.forecastBaseUrl = forecastBaseUrl;
		this.maxDays = maxDays;
	}

	@Override
	public WeatherForecastResponse getForecast(String city, int days) {
		if (city == null || city.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "City is required.");
		}
		if (days < 1 || days > maxDays) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Days must be between 1 and " + maxDays + ".");
		}

		JsonNode location = fetchFirstLocation(city.trim());
		double latitude = location.path("latitude").asDouble();
		double longitude = location.path("longitude").asDouble();
		String resolvedCity = location.path("name").asText(city.trim());

		JsonNode forecastNode = fetchForecast(latitude, longitude, days);
		JsonNode daily = forecastNode.path("daily");
		JsonNode times = daily.path("time");
		JsonNode mins = daily.path("temperature_2m_min");
		JsonNode maxs = daily.path("temperature_2m_max");
		JsonNode codes = daily.path("weather_code");

		List<ForecastDay> forecastDays = new ArrayList<>();
		for (int i = 0; i < times.size(); i++) {
			forecastDays.add(new ForecastDay(
					times.path(i).asText(),
					mins.path(i).asDouble(),
					maxs.path(i).asDouble(),
					codes.path(i).asInt()));
		}

		return new WeatherForecastResponse(
				resolvedCity,
				latitude,
				longitude,
				forecastNode.path("timezone").asText("auto"),
				forecastDays);
	}

	private JsonNode fetchFirstLocation(String city) {
		String uri = UriComponentsBuilder.fromUriString(geocodingBaseUrl)
				.queryParam("name", city)
				.queryParam("count", 1)
				.queryParam("language", "en")
				.queryParam("format", "json")
				.build()
				.toUriString();

		JsonNode root;
		try {
			root = restClient.get()
					.uri(uri)
					.retrieve()
					.body(JsonNode.class);
		} catch (RestClientException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not connect to weather provider.", ex);
		}

		if (root == null || root.path("results").isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "City not found: " + city);
		}
		return root.path("results").path(0);
	}

	private JsonNode fetchForecast(double latitude, double longitude, int days) {
		String uri = UriComponentsBuilder.fromUriString(forecastBaseUrl)
				.queryParam("latitude", latitude)
				.queryParam("longitude", longitude)
				.queryParam("daily", "temperature_2m_min,temperature_2m_max,weather_code")
				.queryParam("timezone", "auto")
				.queryParam("forecast_days", days)
				.build()
				.toUriString();

		JsonNode root;
		try {
			root = restClient.get()
					.uri(uri)
					.retrieve()
					.body(JsonNode.class);
		} catch (RestClientException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not connect to weather provider.", ex);
		}

		if (root == null || root.path("daily").isMissingNode()) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not fetch weather forecast.");
		}
		return root;
	}
}
