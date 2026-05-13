package com.railbook.controller;

import com.railbook.dto.ApiResponse;
import com.railbook.dto.TrainSearchResult;
import com.railbook.entity.Station;
import com.railbook.service.TrainService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/trains")
@RequiredArgsConstructor
public class TrainController {

    private final TrainService trainService;

    @GetMapping("/stations")
    public ResponseEntity<ApiResponse<List<Map<String, String>>>> getStations() {
        try {
            List<Station> stations = trainService.getAllStations();
            List<Map<String, String>> result = stations.stream()
                    .map(s -> {
                        Map<String, String> m = new LinkedHashMap<>();
                        m.put("code", s.getCode());
                        m.put("name", s.getName());
                        m.put("city", s.getCity() != null ? s.getCity() : s.getName());
                        return m;
                    })
                    .sorted(Comparator.comparing(m -> m.get("name")))
                    .toList();
            return ResponseEntity.ok(ApiResponse.ok(result));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error("Could not load stations: " + e.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<TrainSearchResult>>> searchTrains(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam(required = false) String date
    ) {
        LocalDate travelDate = (date != null && !date.isBlank())
                ? LocalDate.parse(date)
                : LocalDate.now();
        List<TrainSearchResult> trains = trainService.searchTrains(
                source.toUpperCase(), destination.toUpperCase(), travelDate
        );
        return ResponseEntity.ok(ApiResponse.ok(trains));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TrainSearchResult>> getTrainById(
            @PathVariable Long id,
            @RequestParam(required = false) String date
    ) {
        LocalDate travelDate = (date != null && !date.isBlank())
                ? LocalDate.parse(date)
                : LocalDate.now();
        TrainSearchResult result = trainService.getTrainById(id, travelDate);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}