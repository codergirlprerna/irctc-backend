package com.railbook.service;

import com.railbook.dto.TrainSearchResult;
import com.railbook.entity.AppConfig;
import com.railbook.repository.AppConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class LiveModeService {

    private final AppConfigRepository appConfigRepository;
    private final TrainService        trainService;
    private final WebClient.Builder   webClientBuilder;

    @Value("${rapidapi.key:}")
    private String rapidApiKey;

    @Value("${rapidapi.host}")
    private String rapidApiHost;

    @Value("${rapidapi.base.url}")
    private String rapidApiBaseUrl;

    private static final String LIVE_KEY    = "live_mode_enabled";
    private static final String WEATHER_KEY = "weather_scheduler_enabled";

    public boolean isLiveModeEnabled() {
        return appConfigRepository.findById(LIVE_KEY)
                .map(c -> "true".equals(c.getValue()))
                .orElse(false);
    }

    public void setLiveMode(boolean enabled) {
        appConfigRepository.save(new AppConfig(LIVE_KEY, String.valueOf(enabled)));
    }

    public boolean isWeatherSchedulerEnabled() {
        return appConfigRepository.findById(WEATHER_KEY)
                .map(c -> "true".equals(c.getValue()))
                .orElse(false);
    }

    public void setWeatherScheduler(boolean enabled) {
        appConfigRepository.save(new AppConfig(WEATHER_KEY, String.valueOf(enabled)));
    }

    public Map<String, Object> getStatus() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("liveModeEnabled",    isLiveModeEnabled());
        status.put("weatherScheduler",   isWeatherSchedulerEnabled());
        status.put("rapidApiConfigured", !rapidApiKey.isBlank());
        return status;
    }

    public List<TrainSearchResult> smartSearch(String source, String destination, String date) {
        LocalDate travelDate = (date != null && !date.isBlank())
                ? LocalDate.parse(date)
                : LocalDate.now();

        if (isLiveModeEnabled() && !rapidApiKey.isBlank()) {
            try {
                List<TrainSearchResult> live = searchRapidApi(source, destination, travelDate);
                if (!live.isEmpty()) return live;
                log.warn("RapidAPI empty — falling back to DB");
            } catch (Exception e) {
                log.warn("RapidAPI failed ({}) — falling back to DB", e.getMessage());
            }
        }
        return trainService.searchTrains(source, destination, travelDate);
    }

    @SuppressWarnings("unchecked")
    private List<TrainSearchResult> searchRapidApi(String source, String destination, LocalDate date) {
        // Try both formats — irctc1 API accepts dd-MM-yyyy
        String formattedDate = String.format("%02d-%02d-%d",
                date.getDayOfMonth(), date.getMonthValue(), date.getYear());

        String url = rapidApiBaseUrl
                + "/api/v3/trainBetweenStations"
                + "?fromStationCode=" + source.toUpperCase()
                + "&toStationCode="   + destination.toUpperCase()
                + "&dateOfJourney="   + formattedDate;

        log.info("RapidAPI call: {}", url);

        Map<?, ?> response;
        try {
            response = webClientBuilder.build()
                    .get().uri(url)
                    .header("X-RapidAPI-Key",  rapidApiKey)
                    .header("X-RapidAPI-Host", rapidApiHost)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            log.error("RapidAPI HTTP error: {}", e.getMessage());
            return List.of();
        }

        if (response == null) return List.of();

        // Log full response for debugging
        log.info("RapidAPI response: status={}, message={}, dataSize={}",
                response.get("status"),
                response.get("message"),
                response.get("data") instanceof List ? ((List<?>)response.get("data")).size() : "null"
        );

        if (!Boolean.TRUE.equals(response.get("status"))) {
            log.warn("RapidAPI status=false: {}", response.get("message"));
            return List.of();
        }

        Object dataObj = response.get("data");
        if (!(dataObj instanceof List<?>)) {
            log.warn("RapidAPI data not a list: {}", dataObj);
            return List.of();
        }

        List<?> rawList = (List<?>) dataObj;
        if (rawList.isEmpty()) {
            log.warn("RapidAPI returned empty list for {} → {} on {}",
                    source, destination, formattedDate);
            return List.of();
        }

        List<TrainSearchResult> results = new ArrayList<>();

        for (Object item : rawList) {
            if (!(item instanceof Map<?, ?> t)) continue;
            try {
                String trainNo   = str(t.get("train_number"));
                String trainName = str(t.get("train_name"));
                String depTime   = str(t.get("from_std"));
                String arrTime   = str(t.get("to_std"));
                String duration  = str(t.get("duration"));
                String fromName  = str(t.get("from_station_name"));
                String toName    = str(t.get("to_station_name"));
                boolean pantry   = Boolean.TRUE.equals(t.get("has_pantry"));
                double distance  = toDouble(t.get("distance"));

                if (trainNo.isBlank()) continue;

                List<String> classes = new ArrayList<>();
                if (t.get("class_type") instanceof List<?> cl) {
                    for (Object c : cl) classes.add(str(c));
                }

                List<String> runDays = new ArrayList<>();
                if (t.get("run_days") instanceof List<?> rd) {
                    for (Object d : rd) runDays.add(str(d));
                }

                long id = 0;
                try { id = Long.parseLong(trainNo.replaceAll("[^0-9]", "")); }
                catch (Exception ignored) {}

                Map<String, String> stationTimes = new LinkedHashMap<>();
                stationTimes.put(source.toUpperCase(),      depTime);
                stationTimes.put(destination.toUpperCase(), arrTime);

                results.add(TrainSearchResult.builder()
                        .id(id)
                        .trainNumber(trainNo)
                        .trainName(trainName)
                        .totalRows(10)
                        .availableSeats(60)
                        .stationTimes(stationTimes)
                        .seats(Collections.emptyList())
                        .duration(duration)
                        .fromStationName(fromName)
                        .toStationName(toName)
                        .hasPantry(pantry)
                        .distance(distance)
                        .classTypes(classes)
                        .runDays(runDays)
                        .isLive(true)
                        .build());

            } catch (Exception e) {
                log.warn("Skipping train: {}", e.getMessage());
            }
        }

        log.info("Parsed {} live trains from RapidAPI", results.size());
        return results;
    }

    private String str(Object val) {
        if (val == null) return "";
        String s = val.toString().trim();
        return s.equalsIgnoreCase("null") ? "" : s;
    }

    private double toDouble(Object val) {
        if (val == null) return 0.0;
        if (val instanceof Number) return ((Number) val).doubleValue();
        try { return Double.parseDouble(val.toString()); }
        catch (Exception e) { return 0.0; }
    }
}