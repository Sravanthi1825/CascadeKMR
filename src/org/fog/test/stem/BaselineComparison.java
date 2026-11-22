
package org.fog.test.stem;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.fog.test.stem.ml.DecisionTreeClassifier;
import org.fog.test.stem.ml.RandomForestClassifier;
import org.fog.test.stem.ml.STEMClassifier;

import org.fog.test.stem.sensor.RealSensorDataLoader;
import org.fog.test.stem.sensor.RealSensorDataLoader.RealSensorSample;
import org.fog.test.stem.sensor.STEMAnomalyGenerator;
import org.fog.test.stem.sensor.STEMAnomalyGenerator.LabeledSample;
import org.fog.test.stem.sensor.RealDataPreprocessor;

import org.fog.test.stem.security.RealSecurityAnalyzer;
import org.fog.test.stem.security.RealSecurityAnalyzer.RealSecurityResult;

import org.fog.test.stem.fusion.RealSensorFusion;
import org.fog.test.stem.fusion.RealSensorFusion.FusionResult;

import org.fog.test.stem.model.RealSTEMFeature;

public class BaselineComparison {

    private static final String DATASET_PATH =
            "dataset/dataset_twosources_downsampled";

    private static final double ANOMALY_RATE = 0.20;

    private static final double ANOMALY_THRESHOLD = 0.40;

    private static final long RANDOM_SEED = 42;

    private static final int MAX_SAMPLES = 1000;

    // STEM voting weight:
    // 30% Decision Tree and 70% Random Forest.

    private static final double STEM_DT_WEIGHT = 0.30;

    public static void main(String[] args) {

        try {
            runComparison();

        } catch (Exception e) {

            System.out.println(
                    "BASELINE COMPARISON ERROR: "
                    + e.getMessage());

            e.printStackTrace();
        }
    }

    private static void runComparison() throws Exception {

        System.out.println("\n====================================");
        System.out.println(" STEM BASELINE COMPARISON");
        System.out.println("====================================");

        // 1. Load original real dataset.

        RealSensorDataLoader loader =
                new RealSensorDataLoader();

        List<RealSensorSample> samples =
                loader.loadFolder(
                        DATASET_PATH,
                        Integer.MAX_VALUE);

        // Temporary sample limit for execution testing.

        if (samples.size() > MAX_SAMPLES) {

            samples = new ArrayList<>(
                    samples.subList(0, MAX_SAMPLES));
        }

        if (samples.size() < 20) {

            throw new IllegalStateException(
                    "Not enough real samples.");
        }

        // 2. Split original dataset into training and testing.

        int split = (int) (samples.size() * 0.80);

        List<RealSensorSample> trainOriginal =
                new ArrayList<>(
                        samples.subList(0, split));

        List<RealSensorSample> testOriginal =
                new ArrayList<>(
                        samples.subList(split, samples.size()));

        System.out.println(
                "Original samples: " + samples.size());

        System.out.println(
                "Training samples: " + trainOriginal.size());

        System.out.println(
                "Testing samples: " + testOriginal.size());

        // 3. Fit preprocessing using training data only.

        RealDataPreprocessor preprocessor =
                new RealDataPreprocessor();

        preprocessor.fit(trainOriginal);

        System.out.println(
                "\nPreprocessor fitted using training samples.");

        // 4. Generate controlled anomalies.

        List<LabeledSample> trainData =
                STEMAnomalyGenerator.generate(
                        trainOriginal,
                        ANOMALY_RATE,
                        RANDOM_SEED);

        List<LabeledSample> testData =
                STEMAnomalyGenerator.generate(
                        testOriginal,
                        ANOMALY_RATE,
                        RANDOM_SEED + 1);

        // 5. Extract STEM features.

        double[][] trainFeatures =
                extractFeatures(
                        trainData,
                        preprocessor);

        double[][] testFeatures =
                extractFeatures(
                        testData,
                        preprocessor);

        int[] trainLabels =
                getLabels(trainData);

        int[] testLabels =
                getLabels(testData);

        System.out.println(
                "Feature count: " + trainFeatures[0].length);

        // 6. Train Decision Tree.

        System.out.println("\nTraining Decision Tree...");

        DecisionTreeClassifier decisionTree =
                new DecisionTreeClassifier();

        decisionTree.train(
                trainFeatures,
                trainLabels);

        System.out.println(
                "Decision Tree training completed.");

        // 7. Train Random Forest.

        System.out.println("\nTraining Random Forest...");

        RandomForestClassifier randomForest =
                new RandomForestClassifier();

        randomForest.train(
                trainFeatures,
                trainLabels);

        System.out.println(
                "Random Forest training completed.");

        // 8. Train proposed STEM.

        System.out.println("\nTraining Proposed STEM...");

        STEMClassifier stem =
                new STEMClassifier(STEM_DT_WEIGHT);

        stem.train(
                trainFeatures,
                trainLabels);

        System.out.println(
                "STEM training completed.");

        // 9. Initialize evaluation metrics.

        ComparisonMetrics dtMetrics =
                new ComparisonMetrics();

        ComparisonMetrics rfMetrics =
                new ComparisonMetrics();

        ComparisonMetrics anomalyMetrics =
                new ComparisonMetrics();

        ComparisonMetrics stemMetrics =
                new ComparisonMetrics();

        int dtRfDifferent = 0;

        int dtStemDifferent = 0;

        System.out.println("\nEvaluating all models...");

        // 10. Evaluate models.

        for (int i = 0; i < testFeatures.length; i++) {

            int actual =
                    testLabels[i] == 0 ? 0 : 1;

            int dtClass =
                    decisionTree.predict(testFeatures[i]);

            int rfClass =
                    randomForest.predict(testFeatures[i]);

            int stemClass =
                    stem.predict(testFeatures[i]);

            int dtPrediction =
                    dtClass == 0 ? 0 : 1;

            int rfPrediction =
                    rfClass == 0 ? 0 : 1;

            int stemPrediction =
                    stemClass == 0 ? 0 : 1;

            // Count prediction differences.

            if (dtClass != rfClass) {
                dtRfDifferent++;
            }

            if (dtClass != stemClass) {
                dtStemDifferent++;
            }

            // Display first 10 probability comparisons.

            if (i < 10) {

                System.out.println("\nSample " + i);

                System.out.println(
                        "Actual class: " + actual);

                System.out.println(
                        "DT probabilities: "
                        + Arrays.toString(
                                decisionTree.predictProbabilities(
                                        testFeatures[i])));

                System.out.println(
                        "RF probabilities: "
                        + Arrays.toString(
                                randomForest.predictProbabilities(
                                        testFeatures[i])));

                System.out.println(
                        "STEM probabilities: "
                        + Arrays.toString(
                                stem.predictProbabilities(
                                        testFeatures[i])));

                System.out.println(
                        "DT prediction: " + dtClass);

                System.out.println(
                        "RF prediction: " + rfClass);

                System.out.println(
                        "STEM prediction: " + stemClass);
            }

            // 11. Anomaly-only baseline.

            double risk = testFeatures[i][24];

            int anomalyPrediction =
                    risk >= ANOMALY_THRESHOLD ? 1 : 0;

            // Update metrics.

            dtMetrics.addResult(
                    actual, dtPrediction);

            rfMetrics.addResult(
                    actual, rfPrediction);

            anomalyMetrics.addResult(
                    actual, anomalyPrediction);

            stemMetrics.addResult(
                    actual, stemPrediction);
        }

        // 12. Display prediction difference check.

        System.out.println("\n====================================");
        System.out.println(" PREDICTION DIFFERENCE CHECK");
        System.out.println("====================================");

        System.out.println(
                "DT vs RF differences: " + dtRfDifferent);

        System.out.println(
                "DT vs STEM differences: " + dtStemDifferent);

        // 13. Print formatted comparison table.

        printComparisonTable(
                dtMetrics,
                rfMetrics,
                anomalyMetrics,
                stemMetrics);

        // 14. Export CSV results.

        exportResults(
                dtMetrics,
                rfMetrics,
                anomalyMetrics,
                stemMetrics);

        System.out.println(
                "\nComparison CSV saved:");

        System.out.println(
                "results/STEM_Baseline_Comparison.csv");
    }

    // Extract 26 STEM features.

    private static double[][] extractFeatures(
            List<LabeledSample> data,
            RealDataPreprocessor preprocessor) {

        double[][] result =
                new double[data.size()]
                        [RealSTEMFeature.FEATURE_COUNT];

        RealSecurityAnalyzer analyzer =
                new RealSecurityAnalyzer();

        RealSensorFusion fusion =
                new RealSensorFusion();

        String previousFile = null;

        for (int i = 0; i < data.size(); i++) {

            LabeledSample item = data.get(i);

            double[] values = item.values;

            double[] gas = new double[8];

            for (int j = 0; j < 8; j++) {
                gas[j] = values[j + 2];
            }

            // Reconstruct sensor sample.

            RealSensorSample sample =
                    new RealSensorSample(
                            i,
                            values[0],
                            values[1],
                            gas,
                            "comparison");

            // Reset temporal history when source changes.

            if (i == 0
                    || !sample.sourceFile.equals(previousFile)) {

                analyzer.reset();
            }

            previousFile = sample.sourceFile;

            // Normalize readings.

            double[] normalized =
                    preprocessor.transform(sample);

            // Perform security analysis.

            RealSecurityResult[] security =
                    analyzer.analyze(sample);

            // Reliability-weighted fusion.

            FusionResult fused =
                    fusion.fuse(
                            normalized,
                            security);

            // Generate feature vector.

            RealSTEMFeature feature =
                    new RealSTEMFeature(
                            fused,
                            security);

            result[i] =
                    feature.getFeatureVector();
        }

        return result;
    }

    // Extract labels.

    private static int[] getLabels(
            List<LabeledSample> data) {

        int[] labels =
                new int[data.size()];

        for (int i = 0; i < data.size(); i++) {

            labels[i] = data.get(i).label;
        }

        return labels;
    }

    // Print formatted comparison table in console.

    private static void printComparisonTable(
            ComparisonMetrics dt,
            ComparisonMetrics rf,
            ComparisonMetrics anomaly,
            ComparisonMetrics stem) {

        System.out.println("\n");

        System.out.println(
                "==========================================================================");

        System.out.println(
                " TABLE: PERFORMANCE COMPARISON OF BASELINE MODELS AND STEM");

        System.out.println(
                "==========================================================================");

        System.out.printf(
                "%-20s %12s %12s %12s %12s %12s%n",
                "Model",
                "Accuracy(%)",
                "Precision",
                "Recall",
                "F1-Score",
                "FPR");

        System.out.println(
                "--------------------------------------------------------------------------");

        printTableRow("Decision Tree", dt);

        printTableRow("Random Forest", rf);

        printTableRow("Anomaly-Only", anomaly);

        printTableRow("Proposed STEM", stem);

        System.out.println(
                "--------------------------------------------------------------------------");

        System.out.println(
                "STEM Voting Weights: DT = 30%, RF = 70%");

        System.out.println(
                "Training Samples: 800");

        System.out.println(
                "Testing Samples: 200");

        System.out.println(
                "Input Features: 26");

        System.out.println(
                "Injected Anomaly Rate: 20%");

        System.out.println(
                "==========================================================================");
    }

    // Print one model's metrics.

    private static void printTableRow(
            String model,
            ComparisonMetrics metrics) {

        System.out.printf(
                Locale.US,
                "%-20s %12.2f %12.4f %12.4f %12.4f %12.4f%n",
                model,
                metrics.getAccuracy() * 100.0,
                metrics.getPrecision(),
                metrics.getRecall(),
                metrics.getF1Score(),
                metrics.getFalsePositiveRate());
    }

    // Export results to CSV.

    private static void exportResults(
            ComparisonMetrics dt,
            ComparisonMetrics rf,
            ComparisonMetrics anomaly,
            ComparisonMetrics stem) throws Exception {

        java.nio.file.Files.createDirectories(
                java.nio.file.Paths.get("results"));

        try (BufferedWriter writer =
                new BufferedWriter(
                        new FileWriter(
                                "results/STEM_Baseline_Comparison.csv"))) {

            writer.write(
                    "Model,Accuracy_Percent,Precision,Recall,"
                    + "F1_Score,False_Positive_Rate");

            writer.newLine();

            writeMetricRow(
                    writer, "Decision Tree", dt);

            writeMetricRow(
                    writer, "Random Forest", rf);

            writeMetricRow(
                    writer, "Anomaly-Only", anomaly);

            writeMetricRow(
                    writer, "Proposed STEM", stem);
        }
    }

    // Write one model's metrics into CSV.

    private static void writeMetricRow(
            BufferedWriter writer,
            String name,
            ComparisonMetrics metrics) throws Exception {

        writer.write(
                String.format(
                        Locale.US,
                        "%s,%.4f,%.4f,%.4f,%.4f,%.4f",
                        name,
                        metrics.getAccuracy() * 100.0,
                        metrics.getPrecision(),
                        metrics.getRecall(),
                        metrics.getF1Score(),
                        metrics.getFalsePositiveRate()));

        writer.newLine();
    }
}
