package com.example.weatherapi.interview.repository;

import com.example.weatherapi.interview.entity.PressureReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface PressureReadingRepository extends JpaRepository<PressureReading, Long> {
    List<PressureReading> findBySensor_IdOrderByRecordedAtDesc(UUID sensorId);

    @Query("SELECT AVG(p.value) FROM PressureReading p WHERE p.recordedAt >= :from AND p.recordedAt <= :to")
    BigDecimal avgValueBetween(@Param("from") Instant from, @Param("to") Instant to);

    @Query("SELECT AVG(p.value) FROM PressureReading p WHERE p.sensor.id = :sensorId AND p.recordedAt >= :from AND p.recordedAt <= :to")
    BigDecimal avgValueForSensor(@Param("sensorId") UUID sensorId, @Param("from") Instant from,
                                 @Param("to") Instant to);
}
