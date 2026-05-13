package com.railbook.repository;

import com.railbook.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByUserFirebaseUidOrderByBookedAtDesc(String uid);

    @Query("""
        SELECT t FROM Ticket t
        WHERE t.train.id = :trainId
          AND t.dateOfTravel = :date
          AND t.status = 'CONFIRMED'
    """)
    List<Ticket> findBookedSeats(@Param("trainId") Long trainId,
                                 @Param("date") LocalDate date);

    @Query("""
        SELECT COUNT(t) FROM Ticket t
        WHERE t.train.id = :trainId
          AND t.dateOfTravel = :date
          AND t.seatRow = :row
          AND t.seatCol = :col
          AND t.status = 'CONFIRMED'
    """)
    long countConflictingBooking(@Param("trainId") Long trainId,
                                 @Param("date") LocalDate date,
                                 @Param("row") int row,
                                 @Param("col") int col);
}