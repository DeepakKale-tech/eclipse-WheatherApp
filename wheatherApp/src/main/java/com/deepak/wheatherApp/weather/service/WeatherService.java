package com.deepak.wheatherApp.weather.service;

import com.deepak.wheatherApp.weather.model.WeatherForecastResponse;

public interface WeatherService {

	WeatherForecastResponse getForecast(String city, int days);
}
