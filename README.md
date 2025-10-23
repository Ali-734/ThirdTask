# Weather Service

Сервис прогноза погоды по городам с кэшированием и визуализацией данных.

## Краткое описание

Сервис предоставляет REST API для получения прогноза погоды на 24 часа для указанного города. Данные кэшируются в памяти на 15 минут для оптимизации производительности. Сервис также генерирует график изменения температуры в виде Base64-кодированного изображения.

**Основные возможности:**
- Получение координат города через API геокодинга
- Получение прогноза погоды на 24 часа
- In-memory кэширование данных на 15 минут
- Генерация графика температуры
- HTTP API для взаимодействия с сервисом
- Веб-интерфейс для тестирования

## Системные требования

- **Java 11** или выше
- **Maven 3.6** или выше

## Быстрый старт

### 1. Клонирование репозитория
```bash
git clone https://github.com/Ali-734/ThirdTask.git
cd ThirdTask
```

### 2. Сборка проекта
```bash
mvn clean package
```

### 3. Запуск сервиса
```bash
java -jar target/weather-service-1.0.0.jar
```

### 4. Проверка работы
Откройте в браузере: **http://localhost:8080**



## Запуск из командной строки

### Полная сборка и запуск
```bash
# Переход в директорию проекта
cd ThirdTask

# Очистка и сборка проекта
mvn clean package

# Запуск сервиса
java -jar target/weather-service-1.0.0.jar
```

### Альтернативные способы запуска

**Запуск через Maven:**
```bash
mvn exec:java -Dexec.mainClass="com.weather.WeatherServiceApplication"
```


## Используемые внешние API

- **Геокодинг**: https://geocoding-api.open-meteo.com/v1/search
- **Прогноз погоды**: https://api.open-meteo.com/v1/forecast

## API Endpoints

### GET /weather?city={city}

Получить прогноз погоды для указанного города.

**Параметры:**
- `city` (обязательный) - название города (например: Moscow, Berlin, London)

**Пример запроса:**
```bash
curl "http://localhost:8080/weather?city=Moscow"
```

**Пример ответа:**
```json
{
  "city": "Moscow",
  "latitude": 55.7558,
  "longitude": 37.6176,
  "hourlyTemperatures": [
    {
      "time": "2024-01-01T00:00",
      "temperature": -5.2
    },
    {
      "time": "2024-01-01T01:00",
      "temperature": -6.1
    }
  ],
  "temperatureChart": "iVBORw0KGgoAAAANSUhEUgAA..."
}
```

## Тестирование

### Веб-интерфейс
Откройте в браузере: **http://localhost:8080/**
- Введите название города (например: Moscow, Berlin, London)
- Нажмите "Получить прогноз погоды"
- Увидите график температуры и данные о погоде

### API тестирование
```bash
# Тест с Москвой
curl "http://localhost:8080/weather?city=Moscow"

# Тест с Берлином
curl "http://localhost:8080/weather?city=Berlin"

# Тест с несуществующим городом
curl "http://localhost:8080/weather?city=NonExistentCity"
```

## Особенности реализации

- **Упрощенная архитектура**: Минимальная сложность без излишних абстракций
- **Кэширование**: In-memory кэш с TTL 15 минут и автоматической очисткой
- **Графики**: Генерация PNG графиков с помощью JFreeChart
- **HTTP сервер**: Простой HTTP сервер без внешних фреймворков
- **HTTP клиент**: Упрощенный клиент без retry логики и connection pooling
- **Обработка ошибок**: Подробное логирование и обработка исключений
- **Graceful shutdown**: Корректное завершение работы сервиса

## Остановка сервиса

Для корректной остановки сервиса используйте **Ctrl+C**. Сервис автоматически:
- Закроет все HTTP соединения
- Остановит кэш и его очистку
- Закроет соединения с внешними API

## Логирование

Сервис использует SLF4J с Simple logger. Логи выводятся в консоль и содержат информацию о:
- Запросах к внешним API
- Операциях кэширования
- Ошибках и исключениях
- Статистике работы сервиса

## Устранение неполадок

### Проблема: "java: command not found"
**Решение:** Убедитесь, что Java установлена и добавлена в PATH.

### Проблема: "mvn: command not found"
**Решение:** Убедитесь, что Maven установлен и добавлен в PATH.

### Проблема: "Address already in use"
**Решение:** Порт 8080 занят. Остановите другие приложения или измените порт в коде.

### Проблема: "No coordinates found for city"
**Решение:** Проверьте правильность написания названия города на английском языке.

## Команды для тестирования после клонирования

```bash
# Клонирование
git clone https://github.com/Ali-734/ThirdTask.git
cd ThirdTask

# Сборка
mvn clean package

# Запуск
java -jar target/weather-service-1.0.0.jar

# Тестирование
curl "http://localhost:8080/weather?city=Moscow"
```

## Лицензия

Этот проект создан в учебных целях.

## Структура проекта

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── weather/
│   │           ├── WeatherServiceApplication.java    # Главный класс
│   │           ├── cache/
│   │           │   └── WeatherCache.java             # In-memory кэширование
│   │           ├── model/
│   │           │   ├── GeocodingResponse.java        # Модель геокодинга
│   │           │   ├── WeatherResponse.java          # Модель погоды
│   │           │   └── WeatherData.java              # Основная модель данных
│   │           ├── server/
│   │           │   └── HttpServer.java               # HTTP сервер
│   │           ├── service/
│   │           │   ├── ChartService.java             # Генерация графиков
│   │           │   ├── GeocodingService.java         # Сервис геокодинга
│   │           │   ├── WeatherService.java           # Сервис погоды
│   │           │   ├── WeatherForecastService.java   # Интерфейс основного сервиса
│   │           │   └── WeatherForecastServiceImpl.java # Реализация основного сервиса
│   │           └── util/
│   │               └── HttpClientUtil.java           # HTTP клиент
│   └── resources/
│       └── static/
│           └── index.html                            # Веб-интерфейс
└── pom.xml                                          # Maven конфигурация
```

