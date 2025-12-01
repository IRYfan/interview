package com.example.genesys.interview.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
