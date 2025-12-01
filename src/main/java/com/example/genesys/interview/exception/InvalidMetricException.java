package com.example.genesys.interview.exception;

public class InvalidMetricException extends RuntimeException {
    
    public InvalidMetricException(String metric) {
        super("Unknown metric: " + metric + ". Valid metrics are: temperature, humidity, pressure");
    }
}
