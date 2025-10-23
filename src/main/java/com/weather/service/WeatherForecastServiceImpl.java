package com.weather.service;

import com.weather.cache.WeatherCache;
import com.weather.model.GeocodingResponse;
import com.weather.model.WeatherData;
import com.weather.model.WeatherResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Реализация основного сервиса прогноза погоды с кэшированием и визуализацией
 */
public class WeatherForecastServiceImpl implements WeatherForecastService {
    private static final Logger logger = LoggerFactory.getLogger(WeatherForecastServiceImpl.class);
    
    private final GeocodingService geocodingService;
    private final WeatherService weatherService;
    private final ChartService chartService;
    private final WeatherCache cache;

    public WeatherForecastServiceImpl() {
        this.geocodingService = new GeocodingService();
        this.weatherService = new WeatherService();
        this.chartService = new ChartService();
        this.cache = new WeatherCache();
    }

    @Override
    public WeatherData getWeatherForecast(String city) throws Exception {
        logger.info("Getting weather forecast for city: {}", city);
        
        // Проверяем кэш
        WeatherData cachedData = cache.get(city);
        if (cachedData != null) {
            logger.info("Returning cached weather data for city: {}", city);
            return cachedData;
        }

        // Получаем данные из API
        WeatherData weatherData = fetchWeatherData(city);
        
        // Кэшируем данные
        cache.put(city, weatherData);
        
        logger.info("Successfully retrieved and cached weather data for city: {}", city);
        return weatherData;
    }

    @Override
    public String getTemperatureChart(String city) throws Exception {
        WeatherData weatherData = getWeatherForecast(city);
        return chartService.generateTemperatureChart(weatherData);
    }

    private WeatherData fetchWeatherData(String city) throws Exception {
        // Получаем координаты города
        GeocodingResponse.GeocodingResult coordinates = geocodingService.getCoordinates(city);
        
        // Получаем прогноз погоды
        WeatherResponse weatherResponse = weatherService.getWeatherForecast(
                coordinates.getLatitude(), 
                coordinates.getLongitude()
        );

        // Преобразуем данные в наш формат
        return convertToWeatherData(city, coordinates, weatherResponse);
    }

    private WeatherData convertToWeatherData(String city, 
                                           GeocodingResponse.GeocodingResult coordinates, 
                                           WeatherResponse weatherResponse) {
        List<WeatherData.HourlyTemperature> hourlyTemperatures = new ArrayList<>();
        
        List<String> times = weatherResponse.getHourly().getTime();
        List<Double> temperatures = weatherResponse.getHourly().getTemperature2m();
        
        for (int i = 0; i < Math.min(times.size(), temperatures.size()); i++) {
            hourlyTemperatures.add(new WeatherData.HourlyTemperature(
                    times.get(i), 
                    temperatures.get(i)
            ));
        }

        return new WeatherData(
                city,
                coordinates.getLatitude(),
                coordinates.getLongitude(),
                hourlyTemperatures
        );
    }

    @Override
    public void shutdown() {
        logger.info("Shutting down weather forecast service");
        try {
            geocodingService.close();
            weatherService.close();
            cache.shutdown();
        } catch (Exception e) {
            logger.error("Error during service shutdown", e);
        }
    }
}
