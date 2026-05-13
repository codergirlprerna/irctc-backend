package com.railbook.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "stations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Station {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code;   // e.g. "NDLS"

    @Column(nullable = false)
    private String name;   // e.g. "New Delhi"

    private String city;
    private String state;
    private Double latitude;
    private Double longitude;
}