package com.weather;

import com.weather.server.HttpServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class WeatherServiceApplication {
    private static final Logger logger = LoggerFactory.getLogger(WeatherServiceApplication.class);

    public static void main(String[] args) {
        logger.info("Starting Weather Service Application");
        
        HttpServer server = new HttpServer();
        
        // Добавляем обработчик для graceful shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Shutdown signal received");
            server.stop();
        }));
        
        try {
            server.start();
        } catch (IOException e) {
            logger.error("Failed to start HTTP server", e);
            System.exit(1);
        }
    }
}
