package com.railbook.repository;

import com.railbook.entity.TrainStation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TrainStationRepository extends JpaRepository<TrainStation, Long> {
    List<TrainStation> findByTrainIdOrderByStopNumber(Long trainId);
    Optional<TrainStation> findByTrainIdAndStationCode(Long trainId, String stationCode);
}