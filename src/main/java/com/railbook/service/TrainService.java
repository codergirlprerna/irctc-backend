package com.railbook.service;

import com.railbook.dto.TrainSearchResult;
import com.railbook.entity.*;
import com.railbook.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TrainService {

    private final TrainRepository        trainRepository;
    private final TrainStationRepository trainStationRepository;
    private final TicketRepository       ticketRepository;
    private final StationRepository      stationRepository;

    public List<Station> getAllStations() {
        return stationRepository.findAll();
    }

    public List<TrainSearchResult> searchTrains(String source, String destination, LocalDate date) {
        List<Train> trains = trainRepository.findTrainsBetweenStations(
                source.toUpperCase(), destination.toUpperCase()
        );
        List<TrainSearchResult> results = new ArrayList<>();
        for (Train train : trains) {
            results.add(buildResult(train, source.toUpperCase(), destination.toUpperCase(), date));
        }
        return results;
    }

    public TrainSearchResult getTrainById(Long id, LocalDate date) {
        Train train = trainRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Train not found"));
        return buildResult(train, null, null, date);
    }

    private TrainSearchResult buildResult(Train train, String src, String dst, LocalDate date) {
        List<TrainStation> stops = trainStationRepository.findByTrainIdOrderByStopNumber(train.getId());

        // Build stationCode → departureTime map
        Map<String, String> stationTimes = new LinkedHashMap<>();
        for (TrainStation ts : stops) {
            stationTimes.put(ts.getStation().getCode(), ts.getDepartureTime());
        }

        // Get booked seats for this date
        List<Ticket> bookedTickets = ticketRepository.findBookedSeats(train.getId(), date);
        Set<String> bookedSet = new HashSet<>();
        for (Ticket t : bookedTickets) {
            bookedSet.add(t.getSeatRow() + "-" + t.getSeatCol());
        }

        // Build 2D seat grid: 0=available, 1=booked
        int rows = train.getTotalRows();
        int cols = train.getTotalCols();
        List<List<Integer>> seatGrid = new ArrayList<>();
        int availableCount = 0;
        for (int r = 0; r < rows; r++) {
            List<Integer> row = new ArrayList<>();
            for (int c = 0; c < cols; c++) {
                int val = bookedSet.contains(r + "-" + c) ? 1 : 0;
                row.add(val);
                if (val == 0) availableCount++;
            }
            seatGrid.add(row);
        }

        return TrainSearchResult.builder()
                .id(train.getId())
                .trainNumber(train.getTrainNumber())
                .trainName(train.getTrainName())
                .totalRows(rows)
                .availableSeats(availableCount)
                .stationTimes(stationTimes)
                .seats(seatGrid)
                .build();
    }
}