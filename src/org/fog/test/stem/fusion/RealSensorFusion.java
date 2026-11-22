
package org.fog.test.stem.fusion;

import org.fog.test.stem.security.RealSecurityAnalyzer;
import org.fog.test.stem.security.RealSecurityAnalyzer.RealSecurityResult;

public class RealSensorFusion {

    private static final int SENSOR_COUNT = 10;

    public static class FusionResult {

        public double fusedValue;
        public double totalReliability;
        public double averageReliability;

        public double[] normalizedValues;
        public double[] reliabilityValues;
        public double[] weightedContributions;

        public FusionResult(
                double fusedValue,
                double totalReliability,
                double averageReliability,
                double[] normalizedValues,
                double[] reliabilityValues,
                double[] weightedContributions) {

            this.fusedValue = fusedValue;
            this.totalReliability = totalReliability;
            this.averageReliability = averageReliability;

            this.normalizedValues = normalizedValues;
            this.reliabilityValues = reliabilityValues;
            this.weightedContributions = weightedContributions;
        }
    }

    // Reliability-weighted fusion of ten real sensor channels.
    public FusionResult fuse(
            double[] normalizedValues,
            RealSecurityResult[] securityResults) {

        if (normalizedValues == null
                || securityResults == null
                || normalizedValues.length != SENSOR_COUNT
                || securityResults.length != SENSOR_COUNT) {

            throw new IllegalArgumentException(
                    "Exactly ten sensor values and security results are required.");
        }

        double[] reliabilityValues =
                new double[SENSOR_COUNT];

        double[] weightedContributions =
                new double[SENSOR_COUNT];

        double weightedSum = 0.0;
        double totalReliability = 0.0;

        for (int i = 0; i < SENSOR_COUNT; i++) {

            if (!Double.isFinite(normalizedValues[i])
                    || normalizedValues[i] < 0.0
                    || normalizedValues[i] > 1.0
                    || securityResults[i] == null) {

                throw new IllegalArgumentException(
                        "Invalid sensor input at channel " + i);
            }

            double reliability =
                    securityResults[i].reliabilityScore;

            if (!Double.isFinite(reliability)
                    || reliability < 0.0
                    || reliability > 1.0) {

                throw new IllegalArgumentException(
                        "Invalid reliability at channel " + i);
            }

            reliabilityValues[i] = reliability;

            weightedContributions[i] =
                    normalizedValues[i] * reliability;

            weightedSum += weightedContributions[i];
            totalReliability += reliability;
        }

        if (totalReliability <= 0.0) {

            throw new IllegalArgumentException(
                    "All sensors have zero reliability.");
        }

        double fusedValue =
                weightedSum / totalReliability;

        double averageReliability =
                totalReliability / SENSOR_COUNT;

        return new FusionResult(
                fusedValue,
                totalReliability,
                averageReliability,
                normalizedValues.clone(),
                reliabilityValues,
                weightedContributions);
    }
}
