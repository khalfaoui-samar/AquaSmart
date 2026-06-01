package com.project.backend.repository;

import com.project.backend.entites.SensorData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SensorDataRepository extends JpaRepository<SensorData, Long> {
    List<SensorData> findTop10ByOrderByTimestampDesc();

    SensorData findTopByOrderByTimestampDesc();

    List<SensorData> findTop50ByOrderByTimestampDesc();

    List<SensorData> findByTimestampBetween(LocalDateTime debut, LocalDateTime fin);
}
