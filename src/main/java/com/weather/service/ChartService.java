package com.weather.service;

import com.weather.model.WeatherData;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.List;

/**
 * Сервис для генерации графиков температуры
 */
public class ChartService {
    private static final Logger logger = LoggerFactory.getLogger(ChartService.class);

    public String generateTemperatureChart(WeatherData weatherData) throws IOException {
        logger.info("Generating temperature chart for city: {}", weatherData.getCity());
        
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        // Добавляем данные о температуре (первые 24 часа)
        List<WeatherData.HourlyTemperature> hourlyData = weatherData.getHourlyTemperatures();
        int dataPoints = Math.min(24, hourlyData.size());
        
        for (int i = 0; i < dataPoints; i++) {
            WeatherData.HourlyTemperature data = hourlyData.get(i);
            String time = data.getTime().substring(11, 16); // Извлекаем только время (HH:MM)
            dataset.addValue(data.getTemperature(), "Температура", time);
        }

        JFreeChart chart = ChartFactory.createLineChart(
                "Прогноз температуры на 24 часа - " + weatherData.getCity(),
                "Время",
                "Температура (°C)",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        // Настройка внешнего вида графика
        chart.getTitle().setFont(java.awt.Font.decode("Arial-BOLD-16"));
        chart.getLegend().setVisible(false);
        
        // Настройка осей
        chart.getCategoryPlot().getDomainAxis().setTickLabelFont(java.awt.Font.decode("Arial-PLAIN-10"));
        chart.getCategoryPlot().getRangeAxis().setTickLabelFont(java.awt.Font.decode("Arial-PLAIN-10"));

        // Конвертируем в Base64
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ChartUtils.writeChartAsPNG(outputStream, chart, 800, 400);
        byte[] chartBytes = outputStream.toByteArray();
        
        String base64Chart = Base64.getEncoder().encodeToString(chartBytes);
        logger.info("Successfully generated temperature chart");
        
        return base64Chart;
    }
}