package com.weather.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.weather.model.WeatherData;
import com.weather.service.WeatherForecastService;
import com.weather.service.WeatherForecastServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HttpServer {
    private static final Logger logger = LoggerFactory.getLogger(HttpServer.class);
    private static final int PORT = 8080;
    private static final int THREAD_POOL_SIZE = 10;
    
    private final WeatherForecastService weatherService;
    private final ObjectMapper objectMapper;
    private final ExecutorService executorService;
    private ServerSocket serverSocket;
    private volatile boolean running = false;

    public HttpServer() {
        this.weatherService = new WeatherForecastServiceImpl();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.executorService = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(PORT);
        running = true;
        logger.info("Weather service HTTP server started on port {}", PORT);
        
        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                executorService.submit(() -> handleRequest(clientSocket));
            } catch (IOException e) {
                if (running) {
                    logger.error("Error accepting client connection", e);
                }
            }
        }
    }

    public void stop() {
        running = false;
        logger.info("Stopping HTTP server...");
        
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            logger.error("Error closing server socket", e);
        }
        
        executorService.shutdown();
        weatherService.shutdown();
        logger.info("HTTP server stopped");
    }

    private void handleRequest(Socket clientSocket) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter writer = new PrintWriter(clientSocket.getOutputStream(), true)) {
            
            String requestLine = reader.readLine();
            if (requestLine == null) return;
            
            logger.info("Received request: {}", requestLine);
            
            String[] requestParts = requestLine.split(" ");
            if (requestParts.length < 2 || !"GET".equals(requestParts[0])) {
                sendErrorResponse(writer, 400, "Bad Request");
                return;
            }
            
            String path = requestParts[1];
            
            if (path.startsWith("/weather")) {
                handleWeatherRequest(path, writer);
            } else if (path.equals("/") || path.equals("/index.html")) {
                handleStaticFile("/index.html", writer);
            } else {
                sendErrorResponse(writer, 404, "Not Found");
            }
            
        } catch (Exception e) {
            logger.error("Error handling request", e);
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                logger.error("Error closing client socket", e);
            }
        }
    }

    private void handleWeatherRequest(String path, PrintWriter writer) {
        try {
            Map<String, String> queryParams = parseQueryParams(path);
            String city = queryParams.get("city");
            
            if (city == null || city.trim().isEmpty()) {
                sendErrorResponse(writer, 400, "City parameter is required");
                return;
            }
            
            city = URLDecoder.decode(city, StandardCharsets.UTF_8);
            logger.info("Processing weather request for city: {}", city);
            
            WeatherData weatherData = weatherService.getWeatherForecast(city);
            String chartBase64 = weatherService.getTemperatureChart(city);
            
            Map<String, Object> response = new HashMap<>();
            response.put("city", weatherData.getCity());
            response.put("latitude", weatherData.getLatitude());
            response.put("longitude", weatherData.getLongitude());
            response.put("hourlyTemperatures", weatherData.getHourlyTemperatures());
            response.put("temperatureChart", chartBase64);
            
            String jsonResponse = objectMapper.writeValueAsString(response);
            sendJsonResponse(writer, jsonResponse);
            
        } catch (Exception e) {
            logger.error("Error processing weather request", e);
            sendErrorResponse(writer, 500, "Internal Server Error: " + e.getMessage());
        }
    }

    private void handleStaticFile(String path, PrintWriter writer) {
        try (InputStream inputStream = getClass().getResourceAsStream("/static" + path)) {
            if (inputStream == null) {
                sendErrorResponse(writer, 404, "File not found");
                return;
            }
            
            byte[] content = inputStream.readAllBytes();
            writer.println("HTTP/1.1 200 OK");
            writer.println("Content-Type: text/html; charset=UTF-8");
            writer.println("Content-Length: " + content.length);
            writer.println();
            writer.print(new String(content, StandardCharsets.UTF_8));
            writer.flush();
            
        } catch (Exception e) {
            logger.error("Error serving static file", e);
            sendErrorResponse(writer, 500, "Internal Server Error");
        }
    }

    private Map<String, String> parseQueryParams(String path) {
        Map<String, String> queryParams = new HashMap<>();
        int questionMarkIndex = path.indexOf('?');
        if (questionMarkIndex != -1) {
            String queryString = path.substring(questionMarkIndex + 1);
            String[] pairs = queryString.split("&");
            for (String pair : pairs) {
                int equalsIndex = pair.indexOf('=');
                if (equalsIndex != -1) {
                    String name = pair.substring(0, equalsIndex);
                    String value = pair.substring(equalsIndex + 1);
                    queryParams.put(name, value);
                }
            }
        }
        return queryParams;
    }

    private void sendJsonResponse(PrintWriter writer, String jsonResponse) {
        writer.println("HTTP/1.1 200 OK");
        writer.println("Content-Type: application/json; charset=UTF-8");
        writer.println("Access-Control-Allow-Origin: *");
        writer.println("Content-Length: " + jsonResponse.getBytes(StandardCharsets.UTF_8).length);
        writer.println();
        writer.print(jsonResponse);
        writer.flush();
    }

    private void sendErrorResponse(PrintWriter writer, int statusCode, String message) {
        String content = String.format("{\"error\":\"%s\"}", message.replace("\"", "\\\""));
        writer.println("HTTP/1.1 " + statusCode + " " + getStatusMessage(statusCode));
        writer.println("Content-Type: application/json; charset=UTF-8");
        writer.println("Content-Length: " + content.getBytes(StandardCharsets.UTF_8).length);
        writer.println();
        writer.println(content);
        writer.flush();
    }

    private String getStatusMessage(int statusCode) {
        switch (statusCode) {
            case 200: return "OK";
            case 400: return "Bad Request";
            case 404: return "Not Found";
            case 500: return "Internal Server Error";
            default: return "Unknown";
        }
    }
}
