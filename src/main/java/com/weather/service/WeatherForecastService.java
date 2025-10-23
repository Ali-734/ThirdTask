package com.weather.service;

import com.weather.model.WeatherData;

/**
 * Основной сервис для получения прогноза погоды с кэшированием и визуализацией
 */
public interface WeatherForecastService {
    
    /**
     * Получает прогноз погоды для указанного города
     * 
     * @param city название города
     * @return данные о погоде с кэшированием
     * @throws Exception если не удалось получить данные
     */
    WeatherData getWeatherForecast(String city) throws Exception;
    
    /**
     * Получает график температуры для указанного города
     * 
     * @param city название города
     * @return Base64-кодированный график температуры
     * @throws Exception если не удалось сгенерировать график
     */
    String getTemperatureChart(String city) throws Exception;
    
    /**
     * Закрывает все ресурсы сервиса
     */
    void shutdown();
}

