package com.railbook.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "station_weather")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StationWeather {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "station_code", nullable = false, unique = true)
    private String stationCode;

    @Column(name = "city_name")
    private String cityName;

    private double temperature;
    private double humidity;

    @Column(name = "wind_speed")
    private double windSpeed;

    @Column(name = "weather_condition")
    private String condition;

    @Column(name = "alert_level", length = 20)
    private String alertLevel = "NONE";  // NONE, CAUTION, WARNING, SEVERE

    @Column(name = "alert_message")
    private String alertMessage;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PreUpdate
    @PrePersist
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}