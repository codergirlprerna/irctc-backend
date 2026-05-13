package com.railbook.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "trains")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Train {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "train_number", nullable = false, unique = true, length = 10)
    private String trainNumber;

    @Column(name = "train_name", nullable = false)
    private String trainName;

    @Column(name = "total_rows")
    private int totalRows;

    @Column(name = "total_cols")
    private int totalCols;

    @OneToMany(mappedBy = "train", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<TrainStation> trainStations;
}