
package org.fog.test.stem.ml;

public class STEMClassifier {

    private final DecisionTreeClassifier decisionTree;
    private final RandomForestClassifier randomForest;

    // Configurable voting weights.
    private final double rho;

    private static final int NUM_CLASSES = 3;

    private boolean trained = false;
    private int numberOfFeatures = -1;

    // Default constructor: 50% DT and 50% RF.
    public STEMClassifier() {
        this(0.5);
    }

    // Custom constructor.
    // rho = Decision Tree weight.
    // (1-rho) = Random Forest weight.
    public STEMClassifier(double rho) {

        if (rho < 0.0 || rho > 1.0
                || !Double.isFinite(rho)) {
            throw new IllegalArgumentException(
                    "Voting weight must be between 0 and 1.");
        }

        this.rho = rho;

        decisionTree = new DecisionTreeClassifier();
        randomForest = new RandomForestClassifier();
    }

    // Train both classifiers.
    public void train(double[][] features, int[] labels) {

        if (features == null || labels == null
                || features.length == 0
                || features.length != labels.length
                || features[0] == null
                || features[0].length == 0) {

            throw new IllegalArgumentException(
                    "Invalid training data.");
        }

        numberOfFeatures = features[0].length;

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

        System.out.println(
                "Decision Tree weight: " + rho);

        System.out.println(
                "Random Forest weight: " + (1.0 - rho));

        System.out.println(
                "Input feature count: " + numberOfFeatures);
    }

    // Combine probability outputs using weighted soft voting.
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

        double[] finalProbabilities =
                new double[NUM_CLASSES];

        for (int i = 0; i < NUM_CLASSES; i++) {

            finalProbabilities[i] =
                    rho * dtProbabilities[i]
                    + (1.0 - rho) * rfProbabilities[i];
        }

        return finalProbabilities;
    }

    // Return the final predicted class.
    public int predict(double[] features) {

        double[] probabilities =
                predictProbabilities(features);

        int predictedClass = 0;

        for (int i = 1; i < probabilities.length; i++) {

            if (probabilities[i] >
                    probabilities[predictedClass]) {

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
        return rho;
    }

    public int getNumberOfFeatures() {
        return numberOfFeatures;
    }

    private void validateFeatures(double[] features) {

        if (features == null
                || features.length != numberOfFeatures) {

            throw new IllegalArgumentException(
                    "Expected " + numberOfFeatures
                    + " input features.");
        }

        for (double value : features) {

            if (!Double.isFinite(value)) {

                throw new IllegalArgumentException(
                        "Feature values must be finite.");
            }
        }
    }
}
