package org.fog.test.stem.security;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

import org.fog.test.stem.sensor.SensorDataGenerator.SensorReading;

public class SecurityAnalyzer {

    private static final int WINDOW_SIZE = 5;
    private static final double Z_THRESHOLD = 3.0;

    private final Map<String, Deque<Double>> residualHistory;
    private final Map<String, Deque<Integer>> anomalyHistory;

    private final Map<String, Double> previousResidual;

    public SecurityAnalyzer() {
        residualHistory = new HashMap<>();
        anomalyHistory = new HashMap<>();
        previousResidual = new HashMap<>();
    }

    public static class SecurityResult {

        public double residual;
        public double anomalyScore;
        public double fluctuationScore;
        public double persistenceScore;

        public double securityRiskScore;
        public double reliabilityScore;

        // Compatibility field for code using "reliability".
        public double reliability;

        public String status;

        public SecurityResult(
                double residual,
                double anomalyScore,
                double fluctuationScore,
                double persistenceScore,
                double securityRiskScore,
                double reliabilityScore,
                String status) {

            this.residual = residual;
            this.anomalyScore = anomalyScore;
            this.fluctuationScore = fluctuationScore;
            this.persistenceScore = persistenceScore;
            this.securityRiskScore = securityRiskScore;
            this.reliabilityScore = reliabilityScore;
            this.reliability = reliabilityScore;
            this.status = status;
        }
    }

    public SecurityResult analyze(
            SensorReading reading,
            double standardDeviation) {

        if (reading == null) {
            throw new IllegalArgumentException(
                    "Sensor reading cannot be null.");
        }

        if (standardDeviation <= 0
                || !Double.isFinite(standardDeviation)) {

            throw new IllegalArgumentException(
                    "Standard deviation must be positive and finite.");
        }

        String sensorName = reading.sensorName;

        // 1. Calculate residual.
        double residual =
                reading.observedValue - reading.normalValue;

        // 2. Calculate normalized anomaly score.
        double zScore =
                Math.abs(residual) / standardDeviation;

        double anomalyScore =
                clamp(zScore / Z_THRESHOLD);

        // 3. Calculate fluctuation using the previous residual.
        double fluctuationScore = 0.0;

        if (previousResidual.containsKey(sensorName)) {

            double previous =
                    previousResidual.get(sensorName);

            fluctuationScore = clamp(
                    Math.abs(residual - previous)
                    / (Z_THRESHOLD * standardDeviation));
        }

        previousResidual.put(sensorName, residual);

        // 4. Maintain temporal history.
        Deque<Double> residuals =
                residualHistory.computeIfAbsent(
                        sensorName,
                        key -> new ArrayDeque<>());

        Deque<Integer> anomalies =
                anomalyHistory.computeIfAbsent(
                        sensorName,
                        key -> new ArrayDeque<>());

        int anomalyFlag =
                zScore >= Z_THRESHOLD ? 1 : 0;

        residuals.addLast(residual);
        anomalies.addLast(anomalyFlag);

        while (residuals.size() > WINDOW_SIZE) {
            residuals.removeFirst();
        }

        while (anomalies.size() > WINDOW_SIZE) {
            anomalies.removeFirst();
        }

        // 5. Calculate temporal persistence.
        int anomalyCount = 0;

        for (Integer value : anomalies) {
            anomalyCount += value;
        }

        double persistenceScore =
                (double) anomalyCount / anomalies.size();

        // 6. Calculate combined security risk.
        double securityRiskScore =
                0.35 * fluctuationScore
                + 0.40 * anomalyScore
                + 0.25 * persistenceScore;

        securityRiskScore = clamp(securityRiskScore);

        // 7. Calculate reliability.
        double reliabilityScore =
                1.0 - securityRiskScore;

        // 8. Assign security status.
        String status;

        if (securityRiskScore >= 0.75) {
            status = "CRITICAL";
        } else if (securityRiskScore >= 0.40) {
            status = "SUSPICIOUS";
        } else {
            status = "NORMAL";
        }

        return new SecurityResult(
                residual,
                anomalyScore,
                fluctuationScore,
                persistenceScore,
                securityRiskScore,
                reliabilityScore,
                status);
    }

    private double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    // Clear history when starting a fresh experiment.
    public void reset() {
        residualHistory.clear();
        anomalyHistory.clear();
        previousResidual.clear();
    }
}