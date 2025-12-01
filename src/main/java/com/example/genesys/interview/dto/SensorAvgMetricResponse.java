package com.example.genesys.interview.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
