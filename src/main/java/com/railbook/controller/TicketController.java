package com.railbook.controller;

import com.railbook.dto.ApiResponse;
import com.railbook.dto.BookTicketRequest;
import com.railbook.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @PostMapping("/book")
    public ResponseEntity<ApiResponse<Map<String, Object>>> book(
            @RequestBody BookTicketRequest req,
            Authentication auth
    ) {
        String uid = (String) auth.getPrincipal();
        Map<String, Object> result = ticketService.bookTicket(uid, req);
        return ResponseEntity.ok(ApiResponse.ok("Ticket booked", result));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancel(
            @PathVariable Long id,
            Authentication auth
    ) {
        String uid = (String) auth.getPrincipal();
        ticketService.cancelTicket(uid, id);
        return ResponseEntity.ok(ApiResponse.ok("Ticket cancelled", null));
    }

    @GetMapping("/my-bookings")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> myBookings(Authentication auth) {
        String uid = (String) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.ok(ticketService.getMyBookings(uid)));
    }
}