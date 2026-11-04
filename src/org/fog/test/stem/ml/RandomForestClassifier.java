
package org.fog.test.stem.ml;

import java.util.Random;

public class RandomForestClassifier {

    private static final int NUMBER_OF_TREES = 10;

    private DecisionTreeClassifier[] trees;

    private boolean trained = false;

    public void train(double[][] features, int[] labels) {

        if (features == null || labels == null
                || features.length == 0
                || features.length != labels.length) {

            throw new IllegalArgumentException(
                    "Invalid training data.");
        }

        int numberOfSamples = features.length;
        int numberOfFeatures = features[0].length;

        trees = new DecisionTreeClassifier[NUMBER_OF_TREES];

        Random random = new Random(42);

        for (int treeIndex = 0;
                treeIndex < NUMBER_OF_TREES;
                treeIndex++) {

            double[][] sampledFeatures =
                    new double[numberOfSamples][numberOfFeatures];

            int[] sampledLabels = new int[numberOfSamples];

            // Bootstrap sampling
            for (int i = 0; i < numberOfSamples; i++) {

                int randomIndex =
                        random.nextInt(numberOfSamples);

                sampledFeatures[i] =
                        features[randomIndex].clone();

                sampledLabels[i] = labels[randomIndex];
            }

            // Train one Decision Tree
            DecisionTreeClassifier tree =
                    new DecisionTreeClassifier();

            tree.train(sampledFeatures, sampledLabels);

            trees[treeIndex] = tree;
        }

        trained = true;
    }

    public double[] predictProbabilities(double[] features) {

        if (!trained) {
            throw new IllegalStateException(
                    "Train Random Forest before prediction.");
        }

        double[] finalProbabilities = new double[3];

        // Collect predictions from all trees
        for (DecisionTreeClassifier tree : trees) {

            double[] probabilities =
                    tree.predictProbabilities(features);

            for (int i = 0; i < 3; i++) {

                finalProbabilities[i] += probabilities[i];
            }
        }

        // Average probabilities
        for (int i = 0; i < 3; i++) {

            finalProbabilities[i] /= NUMBER_OF_TREES;
        }

        return finalProbabilities;
    }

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
}
