
package org.fog.test.stem.security;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

import org.fog.test.stem.sensor.RealSensorDataLoader.RealSensorSample;

public class RealSecurityAnalyzer {

    private static final int WINDOW_SIZE = 20;
    private static final int PERSISTENCE_WINDOW = 5;
    private static final int MIN_HISTORY = 5;

    private final Map<String, Deque<Double>> valueHistory;
    private final Map<String, Deque<Integer>> anomalyHistory;
    private final Map<String, Double> previousValues;

    public RealSecurityAnalyzer() {

        valueHistory = new HashMap<>();
        anomalyHistory = new HashMap<>();
        previousValues = new HashMap<>();
    }

    // Result of analyzing one sensor channel.
    public static class RealSecurityResult {

        public String sensorName;
        public double observedValue;
        public double baseline;
        public double zScore;

        public double anomalyScore;
        public double fluctuationScore;
        public double persistenceScore;

        public double securityRiskScore;
        public double reliabilityScore;

        public String status;

        public RealSecurityResult(
                String sensorName,
                double observedValue,
                double baseline,
                double zScore,
                double anomalyScore,
                double fluctuationScore,
                double persistenceScore,
                double securityRiskScore,
                double reliabilityScore,
                String status) {

            this.sensorName = sensorName;
            this.observedValue = observedValue;
            this.baseline = baseline;
            this.zScore = zScore;
            this.anomalyScore = anomalyScore;
            this.fluctuationScore = fluctuationScore;
            this.persistenceScore = persistenceScore;
            this.securityRiskScore = securityRiskScore;
            this.reliabilityScore = reliabilityScore;
            this.status = status;
        }
    }

    // Analyze all ten sensor channels.
    public RealSecurityResult[] analyze(
            RealSensorSample sample) {

        if (sample == null || sample.gasSensors == null
                || sample.gasSensors.length != 8) {

            throw new IllegalArgumentException(
                    "A sample with eight gas sensors is required.");
        }

        double[] values = new double[10];

        values[0] = sample.temperature;
        values[1] = sample.humidity;

        for (int i = 0; i < 8; i++) {
            values[i + 2] = sample.gasSensors[i];
        }

        String[] names = new String[10];

        names[0] = "Temperature";
        names[1] = "Humidity";

        for (int i = 0; i < 8; i++) {
            names[i + 2] = "Gas_" + (i + 1);
        }

        RealSecurityResult[] results =
                new RealSecurityResult[10];

        for (int i = 0; i < 10; i++) {

            if (!Double.isFinite(values[i])) {
                throw new IllegalArgumentException(
                        "Invalid measurement: " + names[i]);
            }

            results[i] = analyzeChannel(names[i], values[i]);
        }

        return results;
    }

    // Analyze an individual channel.
    private RealSecurityResult analyzeChannel(
            String sensorName,
            double currentValue) {

        Deque<Double> history =
                valueHistory.computeIfAbsent(
                        sensorName, key -> new ArrayDeque<>());

        Deque<Integer> anomalies =
                anomalyHistory.computeIfAbsent(
                        sensorName, key -> new ArrayDeque<>());

        double baseline = currentValue;
        double zScore = 0.0;
        double anomalyScore = 0.0;
        double fluctuationScore = 0.0;

        // Calculate historical baseline.
        if (history.size() >= MIN_HISTORY) {

            double sum = 0.0;

            for (double value : history) {
                sum += value;
            }

            baseline = sum / history.size();

            double variance = 0.0;

            for (double value : history) {

                double difference = value - baseline;
                variance += difference * difference;
            }

            variance /= history.size();

            double standardDeviation = Math.sqrt(variance);

            double scale = Math.max(
                    standardDeviation,
                    Math.max(Math.abs(baseline) * 0.001, 0.000001));

            zScore = Math.abs(currentValue - baseline) / scale;

            anomalyScore = clamp(zScore / 6.0);

            if (previousValues.containsKey(sensorName)) {

                double previous = previousValues.get(sensorName);

                fluctuationScore = clamp(
                        Math.abs(currentValue - previous)
                        / (6.0 * scale));
            }
        }

        // Track anomaly persistence.
        int anomalyFlag = zScore >= 3.0 ? 1 : 0;

        anomalies.addLast(anomalyFlag);

        while (anomalies.size() > PERSISTENCE_WINDOW) {
            anomalies.removeFirst();
        }

        int anomalyCount = 0;

        for (int flag : anomalies) {
            anomalyCount += flag;
        }

        double persistenceScore =
                (double) anomalyCount / anomalies.size();

        // Calculate combined security risk.
        double securityRiskScore =
                0.40 * anomalyScore
                + 0.30 * fluctuationScore
                + 0.30 * persistenceScore;

        securityRiskScore = clamp(securityRiskScore);

        double reliabilityScore =
                1.0 - securityRiskScore;

        String status;

        if (history.size() < MIN_HISTORY) {
            status = "WARMUP";
        } else if (securityRiskScore >= 0.75) {
            status = "CRITICAL";
        } else if (securityRiskScore >= 0.40) {
            status = "SUSPICIOUS";
        } else {
            status = "NORMAL";
        }

        // Store current measurement.
        history.addLast(currentValue);

        while (history.size() > WINDOW_SIZE) {
            history.removeFirst();
        }

        previousValues.put(sensorName, currentValue);

        return new RealSecurityResult(
                sensorName,
                currentValue,
                baseline,
                zScore,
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

    public void reset() {
        valueHistory.clear();
        anomalyHistory.clear();
        previousValues.clear();
    }
}
