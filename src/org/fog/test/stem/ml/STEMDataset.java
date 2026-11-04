
package org.fog.test.stem.ml;

import java.util.Random;

public class STEMDataset {

    public static final int NORMAL = 0;
    public static final int SUSPICIOUS = 1;
    public static final int CRITICAL = 2;

    public static class Dataset {

        public double[][] features;
        public int[] labels;

        public Dataset(double[][] features, int[] labels) {
            this.features = features;
            this.labels = labels;
        }
    }

    // Generate reproducible synthetic training data
    public Dataset generateDataset(int samplesPerClass) {

        if (samplesPerClass <= 0) {
            throw new IllegalArgumentException(
                    "Samples per class must be positive.");
        }

        int totalSamples = samplesPerClass * 3;

        double[][] features = new double[totalSamples][6];
        int[] labels = new int[totalSamples];

        Random random = new Random(42);

        int index = 0;

        // Generate NORMAL samples
        for (int i = 0; i < samplesPerClass; i++) {

            features[index] = generateFeatures(
                    random, 0.05, 0.10, 0.05);

            labels[index] = NORMAL;
            index++;
        }

        // Generate SUSPICIOUS samples
        for (int i = 0; i < samplesPerClass; i++) {

            features[index] = generateFeatures(
                    random, 0.35, 0.45, 0.35);

            labels[index] = SUSPICIOUS;
            index++;
        }

        // Generate CRITICAL samples
        for (int i = 0; i < samplesPerClass; i++) {

            features[index] = generateFeatures(
                    random, 0.75, 0.85, 0.80);

            labels[index] = CRITICAL;
            index++;
        }

        // Shuffle samples to avoid class-order bias
        shuffle(features, labels, random);

        return new Dataset(features, labels);
    }

    private double[] generateFeatures(
            Random random,
            double fusedCenter,
            double riskCenter,
            double anomalyCenter) {

        double fused = randomValue(
                random, fusedCenter, 0.08);

        double fluctuation = randomValue(
                random, riskCenter, 0.08);

        double anomaly = randomValue(
                random, anomalyCenter, 0.08);

        double persistence = randomValue(
                random, riskCenter, 0.08);

        double securityRisk = randomValue(
                random, riskCenter, 0.08);

        // Reliability decreases as security risk increases
        double reliability = clamp(
                1.0 - securityRisk
                + random.nextGaussian() * 0.04);

        return new double[] {
            fused,
            fluctuation,
            anomaly,
            persistence,
            securityRisk,
            reliability
        };
    }

    private double randomValue(
            Random random,
            double center,
            double variation) {

        return clamp(
                center + random.nextGaussian() * variation);
    }

    private double clamp(double value) {

        return Math.max(0.0, Math.min(1.0, value));
    }

    private void shuffle(
            double[][] features,
            int[] labels,
            Random random) {

        for (int i = features.length - 1; i > 0; i--) {

            int j = random.nextInt(i + 1);

            double[] tempFeatures = features[i];
            features[i] = features[j];
            features[j] = tempFeatures;

            int tempLabel = labels[i];
            labels[i] = labels[j];
            labels[j] = tempLabel;
        }
    }
}
