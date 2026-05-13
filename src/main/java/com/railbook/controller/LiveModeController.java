package com.railbook.controller;

import com.railbook.dto.ApiResponse;
import com.railbook.dto.TrainSearchResult;
import com.railbook.service.LiveModeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/live")
@RequiredArgsConstructor
public class LiveModeController {

    private final LiveModeService liveModeService;

    @PostMapping("/toggle")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggle(@RequestParam boolean enabled) {
        liveModeService.setLiveMode(enabled);
        return ResponseEntity.ok(ApiResponse.ok("Live mode " + (enabled ? "ON" : "OFF"), liveModeService.getStatus()));
    }

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> status() {
        return ResponseEntity.ok(ApiResponse.ok(liveModeService.getStatus()));
    }

    @GetMapping("/trains/search")
    public ResponseEntity<ApiResponse<List<TrainSearchResult>>> search(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam(required = false) String date
    ) {
        List<TrainSearchResult> results = liveModeService.smartSearch(source, destination, date);
        return ResponseEntity.ok(ApiResponse.ok(results));
    }
}