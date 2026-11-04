
package org.fog.test.stem.sensor;

import java.util.Random;

public class SensorDataGenerator {

    private final Random random;

    public SensorDataGenerator() {
        random = new Random(42);
    }

    // Represents one simulated sensor reading
    public static class SensorReading {

        public String sensorName;
        public String sensorType;

        public double timestamp;
        public double normalValue;
        public double observedValue;

        public String disturbanceType;
        public boolean disturbed;

        public SensorReading(
                String sensorName,
                String sensorType,
                double timestamp,
                double normalValue,
                double observedValue,
                String disturbanceType,
                boolean disturbed) {

            this.sensorName = sensorName;
            this.sensorType = sensorType;
            this.timestamp = timestamp;
            this.normalValue = normalValue;
            this.observedValue = observedValue;
            this.disturbanceType = disturbanceType;
            this.disturbed = disturbed;
        }
    }

    // Generate one synthetic sensor reading
    public SensorReading generateReading(
            String sensorName,
            String sensorType,
            double timestamp,
            int sampleIndex) {

        double baseline = getBaseline(sensorType);
        double amplitude = getAmplitude(sensorType);
        double frequency = getFrequency(sensorType);
        double noiseLevel = getNoiseLevel(sensorType);

        // Normal periodic sensor behaviour
        double normalValue = baseline
                + amplitude * Math.sin(
                        2 * Math.PI * frequency * timestamp)
                + random.nextGaussian() * noiseLevel;

        double observedValue = normalValue;

        String disturbanceType = "NONE";
        boolean disturbed = false;

        // Disturbance 1: Sudden spike
        if (sampleIndex > 0 && sampleIndex % 20 == 7) {

            observedValue += amplitude * 4.0;

            disturbanceType = "SPIKE";
            disturbed = true;
        }

        // Disturbance 2: Gaussian interference
        else if (sampleIndex > 0 && sampleIndex % 17 == 5) {

            observedValue += random.nextGaussian()
                    * amplitude * 3.0;

            disturbanceType = "GAUSSIAN_NOISE";
            disturbed = true;
        }

        // Disturbance 3: Gradual sensor drift
        else if (sampleIndex > 0
                && sampleIndex % 29 >= 12
                && sampleIndex % 29 <= 16) {

            observedValue += amplitude
                    * 0.5 * (sampleIndex % 29 - 11);

            disturbanceType = "DRIFT";
            disturbed = true;
        }

        return new SensorReading(
                sensorName,
                sensorType,
                timestamp,
                normalValue,
                observedValue,
                disturbanceType,
                disturbed
        );
    }

    private double getBaseline(String type) {

        switch (type) {
            case "TEMPERATURE":
                return 25.0;

            case "HUMIDITY":
                return 55.0;

            case "PRESSURE":
                return 1013.0;

            case "VIBRATION":
                return 0.5;

            case "EMI_INDICATOR":
                return 0.1;

            default:
                return 10.0;
        }
    }

    private double getAmplitude(String type) {

        switch (type) {
            case "TEMPERATURE":
                return 3.0;

            case "HUMIDITY":
                return 8.0;

            case "PRESSURE":
                return 4.0;

            case "VIBRATION":
                return 0.1;

            case "EMI_INDICATOR":
                return 0.02;

            default:
                return 1.0;
        }
    }

    private double getFrequency(String type) {

        switch (type) {
            case "TEMPERATURE":
                return 0.02;

            case "HUMIDITY":
                return 0.015;

            case "PRESSURE":
                return 0.01;

            case "VIBRATION":
                return 0.05;

            case "EMI_INDICATOR":
                return 0.03;

            default:
                return 0.01;
        }
    }

    private double getNoiseLevel(String type) {

        switch (type) {
            case "TEMPERATURE":
                return 0.2;

            case "HUMIDITY":
                return 0.5;

            case "PRESSURE":
                return 0.3;

            case "VIBRATION":
                return 0.02;

            case "EMI_INDICATOR":
                return 0.005;

            default:
                return 0.1;
        }
    }
}
