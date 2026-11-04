
package org.fog.test.stem.model;

import java.util.ArrayList;
import java.util.List;

import org.fog.test.stem.sensor.SensorDataGenerator.SensorReading;
import org.fog.test.stem.security.SecurityAnalyzer.SecurityResult;
import org.fog.test.stem.fusion.SensorFusion.FusionResult;

public class STEMFeature {

    public double fusedValue;

    public double averageFluctuation;
    public double averageAnomaly;
    public double averagePersistence;
    public double averageSecurityRisk;
    public double averageReliability;

    public double[] featureVector;

    public STEMFeature(
            FusionResult fusion,
            List<SecurityResult> securityResults) {

        if (fusion == null || securityResults == null
                || securityResults.isEmpty()) {

            throw new IllegalArgumentException(
                    "Fusion and security results are required.");
        }

        if (fusion.sensorCount != securityResults.size()) {
            throw new IllegalArgumentException(
                    "Sensor count and security result count must match.");
        }

        fusedValue = fusion.fusedValue;

        double fluctuation = 0.0;
        double anomaly = 0.0;
        double persistence = 0.0;
        double risk = 0.0;
        double reliability = 0.0;

        for (SecurityResult result : securityResults) {

            if (result == null) {
                throw new IllegalArgumentException(
                        "Security result cannot be null.");
            }

            fluctuation += result.fluctuationScore;
            anomaly += result.anomalyScore;
            persistence += result.persistenceScore;
            risk += result.securityRiskScore;
            reliability += result.reliabilityScore;
        }

        int count = securityResults.size();

        averageFluctuation = fluctuation / count;
        averageAnomaly = anomaly / count;
        averagePersistence = persistence / count;
        averageSecurityRisk = risk / count;
        averageReliability = reliability / count;

        // Six-feature model input
        featureVector = new double[] {
            fusedValue,
            averageFluctuation,
            averageAnomaly,
            averagePersistence,
            averageSecurityRisk,
            averageReliability
        };
    }

    public double[] getFeatureVector() {
        return featureVector.clone();
    }

    public static double[] createIndividualFeatureVector(
            SensorReading reading,
            SecurityResult security) {

        if (reading == null || security == null) {
            throw new IllegalArgumentException(
                    "Reading and security result are required.");
        }

        return new double[] {
            reading.observedValue,
            security.fluctuationScore,
            security.anomalyScore,
            security.persistenceScore,
            security.securityRiskScore,
            security.reliabilityScore
        };
    }

    public static double[][] createTrainingFeatures(
            List<STEMFeature> samples) {

        if (samples == null) {
            throw new IllegalArgumentException(
                    "Training samples cannot be null.");
        }

        double[][] data = new double[samples.size()][];

        for (int i = 0; i < samples.size(); i++) {

            if (samples.get(i) == null) {
                throw new IllegalArgumentException(
                        "Training sample cannot be null.");
            }

            data[i] = samples.get(i).getFeatureVector();
        }

        return data;
    }

    public static int[] createTrainingLabels(
            List<Integer> labels) {

        if (labels == null) {
            throw new IllegalArgumentException(
                    "Labels cannot be null.");
        }

        int[] result = new int[labels.size()];

        for (int i = 0; i < labels.size(); i++) {

            if (labels.get(i) == null) {
                throw new IllegalArgumentException(
                        "Training label cannot be null.");
            }

            result[i] = labels.get(i);
        }

        return result;
    }

    public static List<Integer> createLabelList(int[] labels) {

        if (labels == null) {
            throw new IllegalArgumentException(
                    "Labels cannot be null.");
        }

        List<Integer> result = new ArrayList<>();

        for (int label : labels) {
            result.add(label);
        }

        return result;
    }
}
