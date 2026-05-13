package com.railbook.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "train_stations",
        uniqueConstraints = @UniqueConstraint(columnNames = {"train_id","station_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TrainStation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "train_id", nullable = false)
    private Train train;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "station_id", nullable = false)
    private Station station;

    @Column(name = "arrival_time", length = 5)
    private String arrivalTime;    // "HH:mm"

    @Column(name = "departure_time", length = 5)
    private String departureTime;  // "HH:mm"

    @Column(name = "stop_number")
    private int stopNumber;
}