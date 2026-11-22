
package org.fog.test.stem.model;

import org.fog.test.stem.fusion.RealSensorFusion.FusionResult;
import org.fog.test.stem.security.RealSecurityAnalyzer.RealSecurityResult;

public class RealSTEMFeature {

    public static final int SENSOR_COUNT = 10;
    public static final int FEATURE_COUNT = 26;

    public double fusedValue;

    public double averageAnomaly;
    public double averageFluctuation;
    public double averagePersistence;
    public double averageSecurityRisk;
    public double averageReliability;

    public double[] featureVector;

    public RealSTEMFeature(
            FusionResult fusion,
            RealSecurityResult[] securityResults) {

        if (fusion == null || securityResults == null
                || securityResults.length != SENSOR_COUNT
                || fusion.normalizedValues == null
                || fusion.normalizedValues.length != SENSOR_COUNT
                || fusion.reliabilityValues == null
                || fusion.reliabilityValues.length != SENSOR_COUNT) {

            throw new IllegalArgumentException(
                    "Valid fusion and ten security results are required.");
        }

        fusedValue = fusion.fusedValue;

        double anomaly = 0.0;
        double fluctuation = 0.0;
        double persistence = 0.0;
        double risk = 0.0;
        double reliability = 0.0;

        for (int i = 0; i < SENSOR_COUNT; i++) {

            RealSecurityResult result = securityResults[i];

            if (result == null) {
                throw new IllegalArgumentException(
                        "Security result cannot be null.");
            }

            anomaly += result.anomalyScore;
            fluctuation += result.fluctuationScore;
            persistence += result.persistenceScore;
            risk += result.securityRiskScore;
            reliability += result.reliabilityScore;
        }

        averageAnomaly = anomaly / SENSOR_COUNT;
        averageFluctuation = fluctuation / SENSOR_COUNT;
        averagePersistence = persistence / SENSOR_COUNT;
        averageSecurityRisk = risk / SENSOR_COUNT;
        averageReliability = reliability / SENSOR_COUNT;

        // Feature vector:
        // 10 normalized measurements
        // 10 reliability values
        // 1 fused value
        // 5 average security features

        featureVector = new double[FEATURE_COUNT];

        int index = 0;

        // Individual normalized sensor measurements.
        for (int i = 0; i < SENSOR_COUNT; i++) {
            featureVector[index++] =
                    fusion.normalizedValues[i];
        }

        // Individual sensor reliability values.
        for (int i = 0; i < SENSOR_COUNT; i++) {
            featureVector[index++] =
                    fusion.reliabilityValues[i];
        }

        // Aggregate features.
        featureVector[index++] = fusedValue;
        featureVector[index++] = averageAnomaly;
        featureVector[index++] = averageFluctuation;
        featureVector[index++] = averagePersistence;
        featureVector[index++] = averageSecurityRisk;
        featureVector[index++] = averageReliability;
    }

    public double[] getFeatureVector() {
        return featureVector.clone();
    }

    public void printFeatures() {

        System.out.println("\n========== REAL STEM FEATURES ==========");

        System.out.println(
                "Fused value: " + fusedValue);

        System.out.println(
                "Average anomaly: " + averageAnomaly);

        System.out.println(
                "Average fluctuation: " + averageFluctuation);

        System.out.println(
                "Average persistence: " + averagePersistence);

        System.out.println(
                "Average security risk: " + averageSecurityRisk);

        System.out.println(
                "Average reliability: " + averageReliability);

        System.out.println(
                "Total feature count: " + featureVector.length);
    }
}
