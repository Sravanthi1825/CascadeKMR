
package org.fog.test.stem;

public class ComparisonMetrics {

    private int truePositive = 0;
    private int trueNegative = 0;
    private int falsePositive = 0;
    private int falseNegative = 0;

    public void addResult(int actual, int predicted) {

        if (actual == 1 && predicted == 1) {
            truePositive++;
        }
        else if (actual == 0 && predicted == 0) {
            trueNegative++;
        }
        else if (actual == 0 && predicted == 1) {
            falsePositive++;
        }
        else if (actual == 1 && predicted == 0) {
            falseNegative++;
        }
    }

    public double getAccuracy() {
        int total = truePositive + trueNegative
                  + falsePositive + falseNegative;

        if (total == 0) return 0;

        return (double) (truePositive + trueNegative) / total;
    }

    public double getPrecision() {
        int total = truePositive + falsePositive;

        if (total == 0) return 0;

        return (double) truePositive / total;
    }

    public double getRecall() {
        int total = truePositive + falseNegative;

        if (total == 0) return 0;

        return (double) truePositive / total;
    }

    public double getF1Score() {
        double precision = getPrecision();
        double recall = getRecall();

        if (precision + recall == 0) return 0;

        return 2 * precision * recall / (precision + recall);
    }

    public double getFalsePositiveRate() {
        int total = falsePositive + trueNegative;

        if (total == 0) return 0;

        return (double) falsePositive / total;
    }

    public void printMetrics(String modelName) {

        System.out.println("\n--- " + modelName + " ---");

        System.out.printf("Accuracy: %.4f%n", getAccuracy());
        System.out.printf("Precision: %.4f%n", getPrecision());
        System.out.printf("Recall: %.4f%n", getRecall());
        System.out.printf("F1 Score: %.4f%n", getF1Score());
        System.out.printf("False Positive Rate: %.4f%n",
                          getFalsePositiveRate());
    }
}
