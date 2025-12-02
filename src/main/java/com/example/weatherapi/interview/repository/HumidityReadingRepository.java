package com.example.weatherapi.interview.repository;

import com.example.weatherapi.interview.entity.HumidityReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface HumidityReadingRepository extends JpaRepository<HumidityReading, Long> {
    List<HumidityReading> findBySensor_IdOrderByRecordedAtDesc(UUID sensorId);

    @Query("SELECT AVG(h.value) FROM HumidityReading h WHERE h.recordedAt >= :from AND h.recordedAt <= :to")
    BigDecimal avgValueBetween(@Param("from") Instant from, @Param("to") Instant to);

    @Query("SELECT AVG(h.value) FROM HumidityReading h WHERE h.sensor.id = :sensorId AND h.recordedAt >= :from AND h.recordedAt <= :to")
    BigDecimal avgValueForSensor(@Param("sensorId") UUID sensorId, @Param("from") Instant from,
                                 @Param("to") Instant to);
}
