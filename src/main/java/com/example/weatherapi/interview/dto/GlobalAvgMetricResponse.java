package com.example.weatherapi.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Response for average metric across ALL sensors (no sensorId field)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GlobalAvgMetricResponse {
    private String metric;
    private LocalDate from;
    private LocalDate to;
    private BigDecimal average;
}
