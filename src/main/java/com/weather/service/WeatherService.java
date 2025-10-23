package com.weather.service;

import com.weather.model.WeatherResponse;
import com.weather.util.HttpClientUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Сервис для получения прогноза погоды
 */
public class WeatherService implements AutoCloseable {
    private static final Logger logger = LoggerFactory.getLogger(WeatherService.class);
    private static final String WEATHER_API_URL = "https://api.open-meteo.com/v1/forecast";
    
    private final HttpClientUtil httpClient;

    public WeatherService() {
        this.httpClient = new HttpClientUtil();
    }

    public WeatherResponse getWeatherForecast(double latitude, double longitude) throws Exception {
        logger.info("Getting weather forecast for coordinates: lat={}, lon={}", latitude, longitude);
        
        String url = String.format("%s?latitude=%s&longitude=%s&hourly=temperature_2m", 
                                 WEATHER_API_URL, 
                                 String.format("%.6f", latitude).replace(',', '.'), 
                                 String.format("%.6f", longitude).replace(',', '.'));
        
        WeatherResponse weatherResponse = httpClient.get(url, WeatherResponse.class);

        logger.info("Successfully retrieved weather forecast with {} hourly data points", 
                   weatherResponse.getHourly().getTime().size());
        
        return weatherResponse;
    }

    @Override
    public void close() throws Exception {
        httpClient.close();
    }
}