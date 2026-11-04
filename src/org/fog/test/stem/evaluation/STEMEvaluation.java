
package org.fog.test.stem.evaluation;

public class STEMEvaluation {

    public static class ClassificationMetrics {

        public double accuracy;
        public double macroPrecision;
        public double macroRecall;
        public double macroF1;

        public double[][] confusionMatrix;

        public ClassificationMetrics(
                double accuracy,
                double macroPrecision,
                double macroRecall,
                double macroF1,
                double[][] confusionMatrix) {

            this.accuracy = accuracy;
            this.macroPrecision = macroPrecision;
            this.macroRecall = macroRecall;
            this.macroF1 = macroF1;
            this.confusionMatrix = confusionMatrix;
        }
    }

    public static class SimulationMetrics {

        public double averageLatency;
        public double totalEnergy;
        public double throughput;
        public double cpuUtilization;
        public double memoryUtilization;
        public double slaViolationRate;

        public SimulationMetrics(
                double averageLatency,
                double totalEnergy,
                double throughput,
                double cpuUtilization,
                double memoryUtilization,
                double slaViolationRate) {

            this.averageLatency = averageLatency;
            this.totalEnergy = totalEnergy;
            this.throughput = throughput;
            this.cpuUtilization = cpuUtilization;
            this.memoryUtilization = memoryUtilization;
            this.slaViolationRate = slaViolationRate;
        }
    }

    // Classification evaluation
    public ClassificationMetrics evaluateClassification(
            int[] actual,
            int[] predicted) {

        if (actual == null || predicted == null
                || actual.length == 0
                || actual.length != predicted.length) {

            throw new IllegalArgumentException(
                    "Invalid actual or predicted labels.");
        }

        int[][] matrix = new int[3][3];

        int correct = 0;

        for (int i = 0; i < actual.length; i++) {

            if (actual[i] < 0 || actual[i] > 2
                    || predicted[i] < 0 || predicted[i] > 2) {

                throw new IllegalArgumentException(
                        "Labels must be 0, 1, or 2.");
            }

            matrix[actual[i]][predicted[i]]++;

            if (actual[i] == predicted[i]) {
                correct++;
            }
        }

        double accuracy =
                (double) correct / actual.length;

        double totalPrecision = 0.0;
        double totalRecall = 0.0;
        double totalF1 = 0.0;

        double[][] confusionMatrix = new double[3][3];

        for (int i = 0; i < 3; i++) {

            double truePositive = matrix[i][i];

            double falsePositive = 0.0;
            double falseNegative = 0.0;

            for (int j = 0; j < 3; j++) {

                if (j != i) {

                    falsePositive += matrix[j][i];
                    falseNegative += matrix[i][j];
                }

                confusionMatrix[i][j] = matrix[i][j];
            }

            double precision =
                    divide(truePositive,
                            truePositive + falsePositive);

            double recall =
                    divide(truePositive,
                            truePositive + falseNegative);

            double f1 =
                    divide(2.0 * precision * recall,
                            precision + recall);

            totalPrecision += precision;
            totalRecall += recall;
            totalF1 += f1;
        }

        return new ClassificationMetrics(
                accuracy,
                totalPrecision / 3.0,
                totalRecall / 3.0,
                totalF1 / 3.0,
                confusionMatrix
        );
    }

    // Simulation performance evaluation
    public SimulationMetrics evaluateSimulation(
            double totalLatency,
            double totalEnergy,
            int completedTasks,
            double simulationTime,
            double cpuUtilization,
            double memoryUtilization,
            int slaViolations) {

        if (completedTasks < 0 || simulationTime <= 0
                || slaViolations < 0
                || slaViolations > completedTasks) {

            throw new IllegalArgumentException(
                    "Invalid simulation measurements.");
        }

        double averageLatency = completedTasks > 0
                ? totalLatency / completedTasks : 0.0;

        double throughput =
                completedTasks / simulationTime;

        double slaViolationRate = completedTasks > 0
                ? (double) slaViolations / completedTasks
                : 0.0;

        return new SimulationMetrics(
                averageLatency,
                totalEnergy,
                throughput,
                cpuUtilization,
                memoryUtilization,
                slaViolationRate
        );
    }

    private double divide(double numerator, double denominator) {

        if (denominator == 0.0) {
            return 0.0;
        }

        return numerator / denominator;
    }

    // Print classification results
    public void printClassificationResults(
            ClassificationMetrics metrics) {

        System.out.println("\n===== STEM CLASSIFICATION RESULTS =====");

        System.out.printf("Accuracy: %.4f%n", metrics.accuracy);
        System.out.printf("Macro Precision: %.4f%n",
                metrics.macroPrecision);
        System.out.printf("Macro Recall: %.4f%n",
                metrics.macroRecall);
        System.out.printf("Macro F1-score: %.4f%n",
                metrics.macroF1);

        System.out.println("\nConfusion Matrix:");
        System.out.println("Rows = Actual, Columns = Predicted");

        for (int i = 0; i < 3; i++) {

            for (int j = 0; j < 3; j++) {

                System.out.print(
                        (int) metrics.confusionMatrix[i][j] + "\t");
            }

            System.out.println();
        }
    }

    // Print simulation results
    public void printSimulationResults(
            SimulationMetrics metrics) {

        System.out.println("\n===== STEM SIMULATION RESULTS =====");

        System.out.printf("Average Latency: %.4f ms%n",
                metrics.averageLatency);

        System.out.printf("Total Energy: %.4f J%n",
                metrics.totalEnergy);

        System.out.printf("Throughput: %.4f tasks/sec%n",
                metrics.throughput);

        System.out.printf("CPU Utilization: %.2f%%%n",
                metrics.cpuUtilization);

        System.out.printf("Memory Utilization: %.2f%%%n",
                metrics.memoryUtilization);

        System.out.printf("SLA Violation Rate: %.2f%%%n",
                metrics.slaViolationRate * 100.0);
    }
}
