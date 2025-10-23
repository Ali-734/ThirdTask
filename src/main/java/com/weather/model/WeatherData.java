package com.weather.model;

import java.time.LocalDateTime;
import java.util.List;

public class WeatherData {
    private final String city;
    private final double latitude;
    private final double longitude;
    private final List<HourlyTemperature> hourlyTemperatures;
    private final LocalDateTime cachedAt;

    public WeatherData(String city, double latitude, double longitude, List<HourlyTemperature> hourlyTemperatures) {
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
        this.hourlyTemperatures = List.copyOf(hourlyTemperatures); // иммутабельная копия
        this.cachedAt = LocalDateTime.now();
    }

    public String getCity() { return city; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public List<HourlyTemperature> getHourlyTemperatures() { return hourlyTemperatures; }
    public LocalDateTime getCachedAt() { return cachedAt; }

    public static class HourlyTemperature {
        private final String time;
        private final double temperature;

        public HourlyTemperature(String time, double temperature) {
            this.time = time;
            this.temperature = temperature;
        }

        public String getTime() { return time; }
        public double getTemperature() { return temperature; }
    }
}
