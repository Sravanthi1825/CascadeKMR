
package org.fog.test.stem.sensor;

import java.util.List;

import org.fog.test.stem.sensor.RealSensorDataLoader.RealSensorSample;

public class RealDataPreprocessor {

    public static final int CHANNEL_COUNT = 10;

    private double[] minimum;
    private double[] maximum;

    private boolean fitted = false;

    public RealDataPreprocessor() {
        minimum = new double[CHANNEL_COUNT];
        maximum = new double[CHANNEL_COUNT];
    }

    // STEP 1: Fit the preprocessor using training data
    public void fit(List<RealSensorSample> trainingSamples) {

        if (trainingSamples == null || trainingSamples.isEmpty()) {
            throw new IllegalArgumentException(
                    "Training samples cannot be empty.");
        }

        for (int i = 0; i < CHANNEL_COUNT; i++) {
            minimum[i] = Double.POSITIVE_INFINITY;
            maximum[i] = Double.NEGATIVE_INFINITY;
        }

        for (RealSensorSample sample : trainingSamples) {

            double[] values = getSensorValues(sample);

            for (int i = 0; i < CHANNEL_COUNT; i++) {

                if (!Double.isFinite(values[i])) {
                    throw new IllegalArgumentException(
                            "Invalid training value at channel " + i);
                }

                if (values[i] < minimum[i]) {
                    minimum[i] = values[i];
                }

                if (values[i] > maximum[i]) {
                    maximum[i] = values[i];
                }
            }
        }

        fitted = true;

        System.out.println(
                "Preprocessor fitted using "
                + trainingSamples.size()
                + " training samples.");
    }

    // STEP 2: Extract the 10 sensor values
    private double[] getSensorValues(RealSensorSample sample) {

        if (sample == null) {
            throw new IllegalArgumentException(
                    "Sensor sample cannot be null.");
        }

        if (sample.gasSensors == null
                || sample.gasSensors.length != 8) {
            throw new IllegalArgumentException(
                    "Expected exactly 8 gas sensor readings.");
        }

        double[] values = new double[CHANNEL_COUNT];

        values[0] = sample.temperature;
        values[1] = sample.humidity;

        for (int i = 0; i < 8; i++) {
            values[i + 2] = sample.gasSensors[i];
        }

        return values;
    }

    // STEP 3: Normalize testing or new sensor data
    public double[] transform(RealSensorSample sample) {

        if (!fitted) {
            throw new IllegalStateException(
                    "Preprocessor has not been fitted.");
        }

        double[] values = getSensorValues(sample);

        double[] normalized = new double[CHANNEL_COUNT];

        for (int i = 0; i < CHANNEL_COUNT; i++) {

            if (!Double.isFinite(values[i])) {
                throw new IllegalArgumentException(
                        "Invalid sensor input at channel " + i);
            }

            double range = maximum[i] - minimum[i];

            if (range == 0) {

                normalized[i] = 0.5;

            } else {

                double value =
                        (values[i] - minimum[i]) / range;

                // Clip values to the range [0, 1]
                normalized[i] = Math.max(
                        0.0,
                        Math.min(1.0, value)
                );
            }
        }

        return normalized;
    }

    // STEP 4: Get training minimum values
    public double[] getMinimum() {
        return minimum.clone();
    }

    // STEP 5: Get training maximum values
    public double[] getMaximum() {
        return maximum.clone();
    }

    // STEP 6: Check whether preprocessing is fitted
    public boolean isFitted() {
        return fitted;
    }
}
