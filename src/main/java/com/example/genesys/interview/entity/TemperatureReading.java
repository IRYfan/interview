package com.example.genesys.interview.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "temperature_readings", indexes = {
        @Index(name = "idx_temp_sensor_recorded_at", columnList = "sensor_id,recorded_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TemperatureReading {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "sensor_id", nullable = false)
    private Sensor sensor;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    @Column(name = "value", precision = 10, scale = 2)
    private BigDecimal value;

}
