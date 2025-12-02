package com.example.weatherapi.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Response for average metric for a specific sensor
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SensorAvgMetricResponse {
    private UUID sensorId;
    private String metric;
    private LocalDate from;
    private LocalDate to;
    private BigDecimal average;
}
