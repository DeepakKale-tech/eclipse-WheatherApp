package com.deepak.wheatherApp.weather.controller;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class WeatherControllerTest {

	@Autowired
	private WeatherController weatherController;

	@Test
	void weatherControllerIsLoaded() {
		assertThat(weatherController).isNotNull();
	}
}
