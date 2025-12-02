package com.example.weatherapi.interview.repository;

import com.example.weatherapi.interview.entity.TemperatureReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface TemperatureReadingRepository extends JpaRepository<TemperatureReading, Long> {
    List<TemperatureReading> findBySensor_IdOrderByRecordedAtDesc(UUID sensorId);

    @Query("SELECT AVG(t.value) FROM TemperatureReading t WHERE t.recordedAt >= :from AND t.recordedAt <= :to")
    BigDecimal avgValueBetween(@Param("from") Instant from, @Param("to") Instant to);

    @Query("SELECT AVG(t.value) FROM TemperatureReading t WHERE t.sensor.id = :sensorId AND t.recordedAt >= :from AND t.recordedAt <= :to")
    BigDecimal avgValueForSensor(@Param("sensorId") UUID sensorId, @Param("from") Instant from,
                                 @Param("to") Instant to);
}
