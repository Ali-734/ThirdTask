package com.weather.service;

import com.weather.model.GeocodingResponse;
import com.weather.util.HttpClientUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Сервис геокодинга для получения координат городов
 */
public class GeocodingService implements AutoCloseable {
    private static final Logger logger = LoggerFactory.getLogger(GeocodingService.class);
    private static final String GEOCODING_API_URL = "https://geocoding-api.open-meteo.com/v1/search";
    
    private final HttpClientUtil httpClient;

    public GeocodingService() {
        this.httpClient = new HttpClientUtil();
    }

    public GeocodingResponse.GeocodingResult getCoordinates(String city) throws Exception {
        logger.info("Getting coordinates for city: {}", city);
        
        GeocodingResponse geocodingResponse = httpClient.getWithParam(
                GEOCODING_API_URL, 
                "name", 
                city, 
                GeocodingResponse.class
        );

        if (geocodingResponse.getResults() == null || geocodingResponse.getResults().isEmpty()) {
            throw new IOException("No coordinates found for city: " + city);
        }

        GeocodingResponse.GeocodingResult result = geocodingResponse.getResults().get(0);
        logger.info("Found coordinates for {}: lat={}, lon={}", 
                   result.getName(), result.getLatitude(), result.getLongitude());
        
        return result;
    }

    @Override
    public void close() throws Exception {
        httpClient.close();
    }
}