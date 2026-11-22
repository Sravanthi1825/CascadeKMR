package org.fog.test.stem;

public class AnomalyOnlyBaseline {

    private double threshold;

    public AnomalyOnlyBaseline(double threshold) {
        setThreshold(threshold);
    }
    public int predict(double anomalyScore) {

        if (anomalyScore >= threshold) {
            return 1; // Anomaly
        }

        return 0; // Normal
    }

    public double getThreshold() {
        return threshold;
    }

    public void setThreshold(double threshold) {
        if (threshold < 0 || threshold > 1) {
            throw new IllegalArgumentException(
                "Threshold must be between 0 and 1"
            );
        }

        this.threshold = threshold;
    }
}
