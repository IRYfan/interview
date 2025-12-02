# Weather Sensor Data Registration and Query REST API Design

### Author: Yifan Pei
### Last updated: 2 Dec 2025

## Prerequisites
1. Diff between Data Registration and Data Persistence 
-> Data registration is boarder and it includes: 
    1. Sending API request
    2. Request processing and validation
    3. Extract data from the payload
    4. Persist

## Tech Stack
1. Main programming language: Java 21 AWS Corretto
2. REST API: OpenAPI
3. Persistence: PostgreSQL
4. Dependencies management: Maven
5. Backend: Springboot
6. Testing: Mockito + JUnit

## Functionalities
1. The ens users could use the `POST` REST endpoint `/api/readings` to register data into target sensor, if the sensor does not exist in the database, a new sensor will be created automatically
2. The end users could use the `GET` REST endpoint `/api/metrics/average` to get average data against one metric across all created sensors
3. The end users could use the `GET` REST endpoint `/api/sensors/{sensorId}/metrics/average` to get one metric average data against one certain sensor
