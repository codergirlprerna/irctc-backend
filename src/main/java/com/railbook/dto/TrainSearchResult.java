package com.railbook.dto;

import lombok.*;
import java.util.List;
import java.util.Map;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class TrainSearchResult {
    // Core — DB + Live dono
    private Long                id;
    private String              trainNumber;
    private String              trainName;
    private int                 totalRows;
    private int                 availableSeats;
    private Map<String, String> stationTimes;
    private List<List<Integer>> seats;

    // Live-only extra fields
    private String       duration;
    private String       fromStationName;
    private String       toStationName;
    private boolean      hasPantry;
    private double       distance;
    private List<String> classTypes;
    private List<String> runDays;
    private boolean      isLive;
}