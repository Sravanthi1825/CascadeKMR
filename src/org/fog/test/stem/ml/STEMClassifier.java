
package org.fog.test.stem.ml;

public class STEMClassifier {

    private final DecisionTreeClassifier decisionTree;
    private final RandomForestClassifier randomForest;

    // Equal weighting for initial experiments
    private static final double RHO = 0.5;
    private static final int NUM_CLASSES = 3;
    private static final int NUM_FEATURES = 6;

    private boolean trained = false;

    public STEMClassifier() {
        decisionTree = new DecisionTreeClassifier();
        randomForest = new RandomForestClassifier();
    }

    // Train both models
    public void train(double[][] features, int[] labels) {

        if (features == null || labels == null
                || features.length == 0
                || features.length != labels.length) {

            throw new IllegalArgumentException(
                    "Training features and labels must be non-empty "
                    + "and have equal sizes.");
        }

        for (double[] sample : features) {
            validateFeatures(sample);
        }

        for (int label : labels) {
            if (label < 0 || label >= NUM_CLASSES) {
                throw new IllegalArgumentException(
                        "Invalid class label: " + label);
            }
        }

        decisionTree.train(features, labels);
        randomForest.train(features, labels);

        trained = true;

        System.out.println(
                "STEM Decision Tree trained successfully.");

        System.out.println(
                "STEM Random Forest trained successfully.");
    }

    // Combine predictions using soft voting
    public double[] predictProbabilities(double[] features) {

        if (!trained) {
            throw new IllegalStateException(
                    "Train STEMClassifier before prediction.");
        }

        validateFeatures(features);

        double[] dtProbabilities =
                decisionTree.predictProbabilities(features);

        double[] rfProbabilities =
                randomForest.predictProbabilities(features);

        if (dtProbabilities == null
                || rfProbabilities == null
                || dtProbabilities.length != NUM_CLASSES
                || rfProbabilities.length != NUM_CLASSES) {

            throw new IllegalStateException(
                    "Classifier returned invalid probability output.");
        }

        double[] finalProbabilities = new double[NUM_CLASSES];

        for (int i = 0; i < NUM_CLASSES; i++) {

            finalProbabilities[i] =
                    RHO * dtProbabilities[i]
                    + (1.0 - RHO) * rfProbabilities[i];
        }

        return finalProbabilities;
    }

    // Return final predicted class
    public int predict(double[] features) {

        double[] probabilities =
                predictProbabilities(features);

        int predictedClass = 0;

        for (int i = 1; i < probabilities.length; i++) {

            if (probabilities[i] > probabilities[predictedClass]) {
                predictedClass = i;
            }
        }

        return predictedClass;
    }

    public String getClassName(int predictedClass) {

        switch (predictedClass) {

            case DecisionTreeClassifier.NORMAL:
                return "NORMAL";

            case DecisionTreeClassifier.SUSPICIOUS:
                return "SUSPICIOUS";

            case DecisionTreeClassifier.CRITICAL:
                return "CRITICAL";

            default:
                return "UNKNOWN";
        }
    }

    public double getRho() {
        return RHO;
    }

    private void validateFeatures(double[] features) {

        if (features == null || features.length != NUM_FEATURES) {
            throw new IllegalArgumentException(
                    "Expected exactly " + NUM_FEATURES
                    + " input features.");
        }

        for (double value : features) {

            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new IllegalArgumentException(
                        "Feature values must be finite.");
            }
        }
    }
}
