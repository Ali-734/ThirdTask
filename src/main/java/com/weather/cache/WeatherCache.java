package com.weather.cache;

import com.weather.model.WeatherData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class WeatherCache {
    private static final Logger logger = LoggerFactory.getLogger(WeatherCache.class);
    private static final int CACHE_TTL_MINUTES = 15;
    
    private final ConcurrentHashMap<String, WeatherData> cache;
    private final ScheduledExecutorService cleanupExecutor;

    public WeatherCache() {
        this.cache = new ConcurrentHashMap<>();
        this.cleanupExecutor = Executors.newSingleThreadScheduledExecutor();
        
        // Запускаем периодическую очистку кэша каждые 5 минут
        cleanupExecutor.scheduleAtFixedRate(this::cleanupExpiredEntries, 5, 5, TimeUnit.MINUTES);
    }

    public void put(String city, WeatherData weatherData) {
        logger.info("Caching weather data for city: {}", city);
        cache.put(city.toLowerCase(), weatherData);
    }

    public WeatherData get(String city) {
        String key = city.toLowerCase();
        WeatherData weatherData = cache.get(key);
        
        if (weatherData == null) {
            logger.info("No cached data found for city: {}", city);
            return null;
        }
        
        if (isExpired(weatherData)) {
            logger.info("Cached data for city {} is expired, removing from cache", city);
            cache.remove(key);
            return null;
        }
        
        logger.debug("Cache hit for city: {}", city);
        return weatherData;
    }

    public boolean contains(String city) {
        WeatherData weatherData = cache.get(city.toLowerCase());
        if (weatherData != null && !isExpired(weatherData)) {
            return true;
        }
        if (weatherData != null) {
            cache.remove(city.toLowerCase());
        }
        return false;
    }

    private boolean isExpired(WeatherData weatherData) {
        LocalDateTime now = LocalDateTime.now();
        long minutesSinceCached = ChronoUnit.MINUTES.between(weatherData.getCachedAt(), now);
        return minutesSinceCached >= CACHE_TTL_MINUTES;
    }

    private void cleanupExpiredEntries() {
        logger.debug("Starting cache cleanup");
        
        long now = System.currentTimeMillis();
        int initialSize = cache.size();
        
        cache.entrySet().removeIf(entry -> isExpired(entry.getValue()));
        
        int removedCount = initialSize - cache.size();
        if (removedCount > 0) {
            logger.info("Cleaned up {} expired cache entries in {} ms", 
                       removedCount, System.currentTimeMillis() - now);
        }
    }

    public void shutdown() {
        logger.info("Shutting down weather cache");
        cleanupExecutor.shutdown();
        try {
            if (!cleanupExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                cleanupExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            cleanupExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public int size() {
        return cache.size();
    }
}
