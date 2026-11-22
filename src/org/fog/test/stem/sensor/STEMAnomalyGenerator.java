
package org.fog.test.stem.sensor;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class STEMAnomalyGenerator {

    public static class LabeledSample {
        public double[] values;
        public int label;
        public String anomalyType;

        public LabeledSample(double[] values, int label,
                             String anomalyType) {
            this.values = values;
            this.label = label;
            this.anomalyType = anomalyType;
        }
    }

    public static List<LabeledSample> generate(
            List<RealSensorDataLoader.RealSensorSample> samples,
            double anomalyRate, long seed) {

        if (samples == null || anomalyRate < 0 || anomalyRate > 1) {
            throw new IllegalArgumentException("Invalid input.");
        }

        Random random = new Random(seed);
        List<LabeledSample> result = new ArrayList<>();

        for (RealSensorDataLoader.RealSensorSample sample : samples) {

            double[] values = new double[10];

            values[0] = sample.temperature;
            values[1] = sample.humidity;

            for (int i = 0; i < 8; i++) {
                values[i + 2] = sample.gasSensors[i];
            }

            int label = 0;
            String type = "Normal";

            if (random.nextDouble() < anomalyRate) {

                int sensorIndex = random.nextInt(10);
                int anomalyType = random.nextInt(3);

                if (anomalyType == 0) {
                    values[sensorIndex] +=
                        Math.max(Math.abs(values[sensorIndex]) * 0.25, 1.0);
                    type = "Spike";
                } else if (anomalyType == 1) {
                    values[sensorIndex] +=
                        Math.max(Math.abs(values[sensorIndex]) * 0.10, 0.5);
                    type = "Drift";
                } else {
                    values[sensorIndex] += random.nextGaussian()
                        * Math.max(Math.abs(values[sensorIndex]) * 0.20, 1.0);
                    type = "Noise";
                }

                label = 2; // Critical = injected anomaly
            }

            result.add(new LabeledSample(values, label, type));
        }

        return result;
    }
}
