package com.railbook.controller;

import com.railbook.dto.ApiResponse;
import com.railbook.entity.StationWeather;
import com.railbook.service.LiveModeService;
import com.railbook.service.WeatherService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/weather")
@RequiredArgsConstructor
public class WeatherController {

    private final WeatherService  weatherService;
    private final LiveModeService liveModeService;

    @GetMapping("/station/{code}")
    public ResponseEntity<ApiResponse<StationWeather>> getStation(@PathVariable String code) {
        return weatherService.getByStation(code)
                .map(w -> ResponseEntity.ok(ApiResponse.ok(w)))
                .orElse(ResponseEntity.ok(ApiResponse.error("No weather data for " + code)));
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<StationWeather>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(weatherService.getAll()));
    }

    @GetMapping("/alerts")
    public ResponseEntity<ApiResponse<List<StationWeather>>> getAlerts() {
        return ResponseEntity.ok(ApiResponse.ok(weatherService.getAlerts()));
    }

    @PostMapping("/scheduler/toggle")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleScheduler(@RequestParam boolean enabled) {
        liveModeService.setWeatherScheduler(enabled);
        if (enabled) {
            // Trigger immediate refresh in background
            new Thread(() -> weatherService.refreshAllStations()).start();
        }
        return ResponseEntity.ok(ApiResponse.ok("Scheduler " + (enabled ? "started" : "stopped"), liveModeService.getStatus()));
    }

    @GetMapping("/scheduler/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> schedulerStatus() {
        return ResponseEntity.ok(ApiResponse.ok(liveModeService.getStatus()));
    }
}