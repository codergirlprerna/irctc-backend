package com.railbook.repository;

import com.railbook.entity.StationWeather;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface StationWeatherRepository extends JpaRepository<StationWeather, Long> {
    Optional<StationWeather> findByStationCode(String stationCode);
    List<StationWeather> findByAlertLevelNot(String alertLevel);
}