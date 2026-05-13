package com.railbook.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class BookTicketRequest {
    private Long   trainId;
    private String source;       // station code
    private String destination;  // station code
    private String dateOfTravel; // "yyyy-MM-dd"
    private int    seatRow;
    private int    seatCol;
}