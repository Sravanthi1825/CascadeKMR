
package org.fog.test.stem.ml;

import java.util.Random;

import org.fog.test.stem.evaluation.STEMEvaluation;
import org.fog.test.stem.evaluation.STEMEvaluation.ClassificationMetrics;

public class STEMTrainingPipeline {

    private static final double TRAIN_RATIO = 0.80;

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println("       STEM ML TRAINING PIPELINE      ");
        System.out.println("======================================");

        // Step 1: Generate synthetic dataset
        STEMDataset generator = new STEMDataset();

        STEMDataset.Dataset dataset =
                generator.generateDataset(300);

        double[][] features = dataset.features;
        int[] labels = dataset.labels;

        System.out.println("Total samples: " + features.length);

        // Step 2: Split dataset into training and testing
        DatasetSplit split = splitDataset(
                features, labels, TRAIN_RATIO, 42);

        System.out.println(
                "Training samples: " + split.trainFeatures.length);

        System.out.println(
                "Testing samples: " + split.testFeatures.length);

        // Step 3: Train Decision Tree
        System.out.println("\nTraining Decision Tree...");

        DecisionTreeClassifier dt =
                new DecisionTreeClassifier();

        dt.train(split.trainFeatures, split.trainLabels);

        // Step 4: Train Random Forest
        System.out.println("Training Random Forest...");

        RandomForestClassifier rf =
                new RandomForestClassifier();

        rf.train(split.trainFeatures, split.trainLabels);

        // Step 5: Train STEM soft-voting classifier
        System.out.println("Training STEM Soft Voting...");

        STEMClassifier stem = new STEMClassifier();

        stem.train(split.trainFeatures, split.trainLabels);

        // Step 6: Generate test predictions
        int[] dtPredictions =
                predictAll(dt, split.testFeatures);

        int[] rfPredictions =
                predictAll(rf, split.testFeatures);

        int[] stemPredictions =
                predictAll(stem, split.testFeatures);

        // Step 7: Evaluate all models
        STEMEvaluation evaluator = new STEMEvaluation();

        System.out.println("\n======================================");
        System.out.println("       MODEL EVALUATION RESULTS       ");
        System.out.println("======================================");

        ClassificationMetrics dtMetrics =
                evaluator.evaluateClassification(
                        split.testLabels, dtPredictions);

        System.out.println("\n--- DECISION TREE ---");
        evaluator.printClassificationResults(dtMetrics);

        ClassificationMetrics rfMetrics =
                evaluator.evaluateClassification(
                        split.testLabels, rfPredictions);

        System.out.println("\n--- RANDOM FOREST ---");
        evaluator.printClassificationResults(rfMetrics);

        ClassificationMetrics stemMetrics =
                evaluator.evaluateClassification(
                        split.testLabels, stemPredictions);

        System.out.println("\n--- STEM SOFT VOTING ---");
        evaluator.printClassificationResults(stemMetrics);

        System.out.println("\n======================================");
        System.out.println("       TRAINING PIPELINE COMPLETE     ");
        System.out.println("======================================");
    }

    // Dataset split structure
    private static class DatasetSplit {

        double[][] trainFeatures;
        int[] trainLabels;

        double[][] testFeatures;
        int[] testLabels;
    }

    // Reproducible randomized 80:20 split
    private static DatasetSplit splitDataset(
            double[][] features,
            int[] labels,
            double trainRatio,
            long seed) {

        if (features == null || labels == null
                || features.length != labels.length
                || features.length < 2
                || trainRatio <= 0.0
                || trainRatio >= 1.0) {

            throw new IllegalArgumentException(
                    "Invalid dataset or split ratio.");
        }

        int total = features.length;

        int trainSize = (int) (total * trainRatio);

        int testSize = total - trainSize;

        int[] indices = new int[total];

        for (int i = 0; i < total; i++) {
            indices[i] = i;
        }

        Random random = new Random(seed);

        // Shuffle indices
        for (int i = total - 1; i > 0; i--) {

            int j = random.nextInt(i + 1);

            int temp = indices[i];
            indices[i] = indices[j];
            indices[j] = temp;
        }

        DatasetSplit split = new DatasetSplit();

        split.trainFeatures =
                new double[trainSize][];

        split.trainLabels =
                new int[trainSize];

        split.testFeatures =
                new double[testSize][];

        split.testLabels =
                new int[testSize];

        // Training data
        for (int i = 0; i < trainSize; i++) {

            int index = indices[i];

            split.trainFeatures[i] =
                    features[index].clone();

            split.trainLabels[i] =
                    labels[index];
        }

        // Testing data
        for (int i = 0; i < testSize; i++) {

            int index = indices[trainSize + i];

            split.testFeatures[i] =
                    features[index].clone();

            split.testLabels[i] =
                    labels[index];
        }

        return split;
    }

    // Predict every test sample
    private static int[] predictAll(
            DecisionTreeClassifier model,
            double[][] testFeatures) {

        int[] predictions = new int[testFeatures.length];

        for (int i = 0; i < testFeatures.length; i++) {
            predictions[i] = model.predict(testFeatures[i]);
        }

        return predictions;
    }

    private static int[] predictAll(
            RandomForestClassifier model,
            double[][] testFeatures) {

        int[] predictions = new int[testFeatures.length];

        for (int i = 0; i < testFeatures.length; i++) {
            predictions[i] = model.predict(testFeatures[i]);
        }

        return predictions;
    }

    private static int[] predictAll(
            STEMClassifier model,
            double[][] testFeatures) {

        int[] predictions = new int[testFeatures.length];

        for (int i = 0; i < testFeatures.length; i++) {
            predictions[i] = model.predict(testFeatures[i]);
        }

        return predictions;
    }
}
