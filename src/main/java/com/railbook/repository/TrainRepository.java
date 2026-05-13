package com.railbook.repository;

import com.railbook.entity.Train;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TrainRepository extends JpaRepository<Train, Long> {

    @Query("""
        SELECT DISTINCT t FROM Train t
        JOIN t.trainStations src
        JOIN t.trainStations dst
        WHERE UPPER(src.station.code) = UPPER(:source)
          AND UPPER(dst.station.code) = UPPER(:destination)
          AND src.stopNumber < dst.stopNumber
    """)
    List<Train> findTrainsBetweenStations(
            @Param("source")      String source,
            @Param("destination") String destination
    );
}