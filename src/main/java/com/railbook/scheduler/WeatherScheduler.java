package com.railbook.scheduler;

import com.railbook.service.LiveModeService;
import com.railbook.service.WeatherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class WeatherScheduler {

    private final WeatherService  weatherService;
    private final LiveModeService liveModeService;

    // Runs every 30 minutes
    @Scheduled(fixedDelay = 30 * 60 * 1000)
    public void refreshWeather() {
        if (!liveModeService.isWeatherSchedulerEnabled()) {
            log.debug("Weather scheduler is OFF — skipping");
            return;
        }
        log.info("Weather scheduler running — fetching all stations...");
        weatherService.refreshAllStations();
        log.info("Weather scheduler done");
    }
}