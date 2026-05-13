package com.railbook.service;

import com.railbook.entity.StationWeather;
import com.railbook.repository.StationRepository;
import com.railbook.repository.StationWeatherRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherService {

    private final StationWeatherRepository weatherRepository;
    private final StationRepository        stationRepository;
    private final WebClient.Builder        webClientBuilder;

    @Value("${openweather.api.key}")
    private String apiKey;

    @Value("${openweather.base.url}")
    private String baseUrl;

    public void refreshAllStations() {
        stationRepository.findAll().forEach(station -> {
            try {
                fetchAndSave(
                        station.getCode(),
                        station.getName(),
                        station.getLatitude(),
                        station.getLongitude()
                );
            } catch (Exception e) {
                log.warn("Weather fetch failed for {}: {}", station.getCode(), e.getMessage());
            }
        });
    }

    private void fetchAndSave(String code, String city, Double lat, Double lon) {
        if (lat == null || lon == null) {
            log.warn("Skipping {} — no coordinates", code);
            return;
        }

        String url = String.format(
                "%s/weather?lat=%s&lon=%s&appid=%s&units=metric",
                baseUrl, lat, lon, apiKey
        );

        Map<?, ?> response;
        try {
            response = webClientBuilder.build()
                    .get().uri(url)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            log.warn("HTTP error fetching weather for {}: {}", code, e.getMessage());
            return;
        }

        if (response == null) return;

        // Cast to raw Map to avoid wildcard issues
        Map<Object, Object> mainMap = castMap(response.get("main"));
        Map<Object, Object> windMap = castMap(response.get("wind"));
        List<?>             weather = (List<?>) response.get("weather");

        if (mainMap == null) {
            log.warn("No 'main' block in weather response for {}", code);
            return;
        }

        double temp     = toDouble(mainMap.get("temp"));
        double humidity = toDouble(mainMap.get("humidity"));
        double windSpd  = windMap != null ? toDouble(windMap.get("speed")) : 0.0;

        String cond = "Clear";
        if (weather != null && !weather.isEmpty()) {
            Map<Object, Object> w0 = castMap(weather.get(0));
            if (w0 != null) {
                Object mainVal = w0.get("main");
                if (mainVal != null) cond = mainVal.toString();
            }
        }

        String alertLevel   = "NONE";
        String alertMessage = null;

        if (cond.contains("Thunderstorm")) {
            alertLevel   = "SEVERE";
            alertMessage = "Thunderstorm alert — severe delays possible";
        } else if (cond.contains("Snow")) {
            alertLevel   = "SEVERE";
            alertMessage = "Heavy snow — major delays expected";
        } else if (cond.contains("Fog") || cond.contains("Mist") || cond.contains("Haze")) {
            alertLevel   = "WARNING";
            alertMessage = "Low visibility due to fog — delays likely";
        } else if (cond.contains("Rain") || cond.contains("Drizzle")) {
            alertLevel   = "CAUTION";
            alertMessage = "Rain alert — minor delays possible";
        } else if (windSpd > 20) {
            alertLevel   = "CAUTION";
            alertMessage = "High winds — minor delays possible";
        } else if (temp > 45) {
            alertLevel   = "WARNING";
            alertMessage = "Extreme heat alert — track checks in progress";
        }

        StationWeather sw = weatherRepository.findByStationCode(code)
                .orElse(StationWeather.builder().stationCode(code).build());

        sw.setCityName(city);
        sw.setTemperature(temp);
        sw.setHumidity(humidity);
        sw.setWindSpeed(windSpd);
        sw.setCondition(cond);
        sw.setAlertLevel(alertLevel);
        sw.setAlertMessage(alertMessage);

        weatherRepository.save(sw);
        log.info("Weather saved — {} {}°C {} alert={}", code, temp, cond, alertLevel);
    }

    // Helper — safely cast wildcard map to usable map
    @SuppressWarnings("unchecked")
    private Map<Object, Object> castMap(Object obj) {
        if (obj instanceof Map<?, ?>) return (Map<Object, Object>) obj;
        return null;
    }

    private double toDouble(Object val) {
        if (val == null) return 0.0;
        if (val instanceof Number) return ((Number) val).doubleValue();
        try { return Double.parseDouble(val.toString()); }
        catch (Exception e) { return 0.0; }
    }

    public Optional<StationWeather> getByStation(String code) {
        return weatherRepository.findByStationCode(code.toUpperCase());
    }

    public List<StationWeather> getAll() {
        return weatherRepository.findAll();
    }

    public List<StationWeather> getAlerts() {
        return weatherRepository.findByAlertLevelNot("NONE");
    }
}