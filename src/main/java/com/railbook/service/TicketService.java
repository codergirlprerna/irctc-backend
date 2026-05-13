package com.railbook.service;

import com.railbook.dto.BookTicketRequest;
import com.railbook.entity.*;
import com.railbook.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository       ticketRepository;
    private final TrainRepository        trainRepository;
    private final StationRepository      stationRepository;
    private final TrainStationRepository trainStationRepository;

    @Transactional
    public Map<String, Object> bookTicket(String uid, BookTicketRequest req) {
        LocalDate date = LocalDate.parse(req.getDateOfTravel());

        if (date.isBefore(LocalDate.now()))
            throw new RuntimeException("Cannot book for a past date");

        Train train = trainRepository.findById(req.getTrainId())
                .orElseThrow(() -> new RuntimeException("Train not found"));

        Station src = stationRepository.findByCode(req.getSource().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Source station not found: " + req.getSource()));

        Station dst = stationRepository.findByCode(req.getDestination().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Destination station not found: " + req.getDestination()));

        long conflict = ticketRepository.countConflictingBooking(
                train.getId(), date, req.getSeatRow(), req.getSeatCol()
        );
        if (conflict > 0)
            throw new RuntimeException("Seat already booked. Please select another seat.");

        if (req.getSeatRow() < 0 || req.getSeatRow() >= train.getTotalRows()
                || req.getSeatCol() < 0 || req.getSeatCol() >= train.getTotalCols())
            throw new RuntimeException("Invalid seat selection");

        String[] colLabels = {"A","B","C","D","E","F"};
        String seatNumber  = (req.getSeatRow() + 1) + colLabels[req.getSeatCol()];

        Ticket ticket = Ticket.builder()
                .userFirebaseUid(uid)
                .train(train)
                .sourceStation(src)
                .destinationStation(dst)
                .dateOfTravel(date)
                .seatRow(req.getSeatRow())
                .seatCol(req.getSeatCol())
                .seatNumber(seatNumber)
                .status(Ticket.TicketStatus.CONFIRMED)
                .build();

        ticket = ticketRepository.save(ticket);

        // Fetch stops separately to avoid lazy load NPE
        List<TrainStation> stops = trainStationRepository
                .findByTrainIdOrderByStopNumber(train.getId());

        String depTime = "--";
        String arrTime = "--";
        for (TrainStation ts : stops) {
            if (ts.getStation().getCode().equalsIgnoreCase(src.getCode()))
                depTime = ts.getDepartureTime();
            if (ts.getStation().getCode().equalsIgnoreCase(dst.getCode()))
                arrTime = ts.getArrivalTime();
        }

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("id",            ticket.getId().toString());
        resp.put("trainName",     train.getTrainName());
        resp.put("trainNumber",   train.getTrainNumber());
        resp.put("source",        src.getCode());
        resp.put("destination",   dst.getCode());
        resp.put("dateOfTravel",  date.toString());
        resp.put("seatNumber",    seatNumber);
        resp.put("departureTime", depTime);
        resp.put("arrivalTime",   arrTime);
        resp.put("status",        "CONFIRMED");
        resp.put("bookedAt",      ticket.getBookedAt().toString());
        return resp;
    }

    @Transactional
    public void cancelTicket(String uid, Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        if (!ticket.getUserFirebaseUid().equals(uid))
            throw new RuntimeException("Unauthorized — this ticket belongs to another user");
        if (ticket.getStatus() == Ticket.TicketStatus.CANCELLED)
            throw new RuntimeException("Ticket is already cancelled");
        ticket.setStatus(Ticket.TicketStatus.CANCELLED);
        ticketRepository.save(ticket);
    }

    public List<Map<String, Object>> getMyBookings(String uid) {
        List<Ticket> tickets = ticketRepository
                .findByUserFirebaseUidOrderByBookedAtDesc(uid);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Ticket t : tickets) {
            List<TrainStation> stops = trainStationRepository
                    .findByTrainIdOrderByStopNumber(t.getTrain().getId());

            String depTime = "--";
            String arrTime = "--";
            for (TrainStation ts : stops) {
                if (ts.getStation().getCode().equalsIgnoreCase(t.getSourceStation().getCode()))
                    depTime = ts.getDepartureTime();
                if (ts.getStation().getCode().equalsIgnoreCase(t.getDestinationStation().getCode()))
                    arrTime = ts.getArrivalTime();
            }

            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id",            t.getId().toString());
            m.put("trainName",     t.getTrain().getTrainName());
            m.put("trainNumber",   t.getTrain().getTrainNumber());
            m.put("source",        t.getSourceStation().getCode());
            m.put("destination",   t.getDestinationStation().getCode());
            m.put("dateOfTravel",  t.getDateOfTravel().toString());
            m.put("seatNumber",    t.getSeatNumber());
            m.put("departureTime", depTime);
            m.put("arrivalTime",   arrTime);
            m.put("status",        t.getStatus().name());
            m.put("bookedAt",      t.getBookedAt().toString());
            result.add(m);
        }
        return result;
    }
}