
package org.fog.test.stem.fusion;

import java.util.ArrayList;
import java.util.List;

import org.fog.test.stem.sensor.SensorDataGenerator.SensorReading;
import org.fog.test.stem.security.SecurityAnalyzer.SecurityResult;

public class SensorFusion {

    // Stores the fusion output.
    public static class FusionResult {

        public double fusedValue;
        public double totalReliability;
        public int sensorCount;

        public List<Double> normalizedValues;
        public List<Double> reliabilityValues;
        public List<String> sensorNames;
        public List<String> sensorTypes;

        public FusionResult(
                double fusedValue,
                double totalReliability,
                int sensorCount,
                List<Double> normalizedValues,
                List<Double> reliabilityValues,
                List<String> sensorNames,
                List<String> sensorTypes) {

            this.fusedValue = fusedValue;
            this.totalReliability = totalReliability;
            this.sensorCount = sensorCount;

            this.normalizedValues = normalizedValues;
            this.reliabilityValues = reliabilityValues;
            this.sensorNames = sensorNames;
            this.sensorTypes = sensorTypes;
        }
    }

    // Perform reliability-weighted multisensor fusion.
    public FusionResult fuse(
            List<SensorReading> readings,
            List<SecurityResult> securityResults) {

        if (readings == null || securityResults == null) {
            throw new IllegalArgumentException(
                    "Readings and security results cannot be null.");
        }

        if (readings.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one sensor reading is required.");
        }

        if (readings.size() != securityResults.size()) {
            throw new IllegalArgumentException(
                    "Readings and security results count must match.");
        }

        List<Double> normalizedValues = new ArrayList<>();
        List<Double> reliabilityValues = new ArrayList<>();
        List<String> sensorNames = new ArrayList<>();
        List<String> sensorTypes = new ArrayList<>();

        double weightedSum = 0.0;
        double totalReliability = 0.0;

        for (int i = 0; i < readings.size(); i++) {

            SensorReading reading = readings.get(i);
            SecurityResult security = securityResults.get(i);

            if (reading == null || security == null) {
                throw new IllegalArgumentException(
                        "Sensor reading or security result is null.");
            }

            if (!Double.isFinite(reading.observedValue)
                    || !Double.isFinite(security.securityRiskScore)) {

                throw new IllegalArgumentException(
                        "Sensor values and security risk must be finite.");
            }

            // Normalize the sensor reading.
            double normalizedValue = normalize(
                    reading.sensorType,
                    reading.observedValue);

            // Reliability is calculated from security risk.
            double risk = clamp(security.securityRiskScore);
            double reliability = 1.0 - risk;

            normalizedValues.add(normalizedValue);
            reliabilityValues.add(reliability);

            sensorNames.add(reading.sensorName);
            sensorTypes.add(reading.sensorType);

            weightedSum += normalizedValue * reliability;
            totalReliability += reliability;
        }

        if (totalReliability <= 0.0) {
            throw new IllegalArgumentException(
                    "All sensors have zero reliability.");
        }

        // Reliability-weighted fusion.
        double fusedValue = weightedSum / totalReliability;

        return new FusionResult(
                fusedValue,
                totalReliability,
                readings.size(),
                normalizedValues,
                reliabilityValues,
                sensorNames,
                sensorTypes);
    }

    // Normalize different sensor measurements into [0,1].
    private double normalize(
            String sensorType,
            double value) {

        if (sensorType == null) {
            throw new IllegalArgumentException(
                    "Sensor type cannot be null.");
        }

        double min;
        double max;

        switch (sensorType.toLowerCase().trim()) {

            case "temperature":
            case "temp":
                min = 0.0;
                max = 50.0;
                break;

            case "humidity":
                min = 0.0;
                max = 100.0;
                break;

            case "pressure":
                min = 950.0;
                max = 1050.0;
                break;

            case "vibration":
                min = 0.0;
                max = 2.0;
                break;

            case "emi":
            case "emi_indicator":
                min = 0.0;
                max = 1.0;
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported sensor type: " + sensorType);
        }

        double normalized = (value - min) / (max - min);

        return clamp(normalized);
    }

    private double clamp(double value) {

        return Math.max(0.0, Math.min(1.0, value));
    }
}
