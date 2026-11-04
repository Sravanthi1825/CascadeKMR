
package org.fog.test.stem.ml;

import java.util.ArrayList;
import java.util.List;

public class DecisionTreeClassifier {

    public static final int NORMAL = 0;
    public static final int SUSPICIOUS = 1;
    public static final int CRITICAL = 2;

    private static final int MAX_DEPTH = 5;
    private static final int MIN_SAMPLES = 2;

    private static class Node {

        int featureIndex;
        double threshold;

        Node left;
        Node right;

        double[] probabilities;

        boolean isLeaf;
    }

    private Node root;

    private static class Sample {

        double[] features;
        int label;

        Sample(double[] features, int label) {
            this.features = features;
            this.label = label;
        }
    }

    public void train(double[][] features, int[] labels) {

        if (features == null || labels == null
                || features.length == 0
                || features.length != labels.length) {

            throw new IllegalArgumentException(
                    "Invalid training data.");
        }

        if (features[0] == null || features[0].length == 0) {
            throw new IllegalArgumentException(
                    "Feature vectors cannot be empty.");
        }

        List<Sample> samples = new ArrayList<>();

        for (int i = 0; i < features.length; i++) {

            if (features[i] == null
                    || features[i].length != features[0].length) {
                throw new IllegalArgumentException(
                        "All feature vectors must have equal length.");
            }

            if (labels[i] < NORMAL || labels[i] > CRITICAL) {
                throw new IllegalArgumentException(
                        "Invalid class label.");
            }

            samples.add(new Sample(features[i], labels[i]));
        }

        root = buildTree(samples, 0);
    }

    private Node buildTree(List<Sample> samples, int depth) {

        Node node = new Node();

        node.probabilities = calculateProbabilities(samples);

        if (depth >= MAX_DEPTH
                || samples.size() < MIN_SAMPLES
                || isPure(samples)) {

            node.isLeaf = true;
            return node;
        }

        Split bestSplit = findBestSplit(samples);

        if (bestSplit == null
                || bestSplit.gain <= 0.000001) {

            node.isLeaf = true;
            return node;
        }

        List<Sample> leftSamples = new ArrayList<>();
        List<Sample> rightSamples = new ArrayList<>();

        for (Sample sample : samples) {

            if (sample.features[bestSplit.feature]
                    <= bestSplit.threshold) {

                leftSamples.add(sample);

            } else {

                rightSamples.add(sample);
            }
        }

        if (leftSamples.isEmpty() || rightSamples.isEmpty()) {
            node.isLeaf = true;
            return node;
        }

        node.featureIndex = bestSplit.feature;
        node.threshold = bestSplit.threshold;

        node.left = buildTree(leftSamples, depth + 1);
        node.right = buildTree(rightSamples, depth + 1);

        return node;
    }

    private static class Split {

        int feature;
        double threshold;
        double gain;
    }

    private Split findBestSplit(List<Sample> samples) {

        double parentGini = calculateGini(samples);

        Split best = null;

        int featureCount = samples.get(0).features.length;

        for (int feature = 0; feature < featureCount; feature++) {

            for (Sample sample : samples) {

                double threshold = sample.features[feature];

                List<Sample> left = new ArrayList<>();
                List<Sample> right = new ArrayList<>();

                for (Sample current : samples) {

                    if (current.features[feature] <= threshold) {
                        left.add(current);
                    } else {
                        right.add(current);
                    }
                }

                if (left.isEmpty() || right.isEmpty()) {
                    continue;
                }

                double weightedGini =
                        (left.size() * calculateGini(left)
                        + right.size() * calculateGini(right))
                        / samples.size();

                double gain = parentGini - weightedGini;

                if (best == null || gain > best.gain) {

                    best = new Split();
                    best.feature = feature;
                    best.threshold = threshold;
                    best.gain = gain;
                }
            }
        }

        return best;
    }

    private double calculateGini(List<Sample> samples) {

        double[] counts = new double[3];

        for (Sample sample : samples) {
            counts[sample.label]++;
        }

        double gini = 1.0;

        for (double count : counts) {

            double probability = count / samples.size();

            gini -= probability * probability;
        }

        return gini;
    }

    private double[] calculateProbabilities(List<Sample> samples) {

        double[] counts = new double[3];

        for (Sample sample : samples) {
            counts[sample.label]++;
        }

        for (int i = 0; i < counts.length; i++) {
            counts[i] /= samples.size();
        }

        return counts;
    }

    private boolean isPure(List<Sample> samples) {

        int firstLabel = samples.get(0).label;

        for (Sample sample : samples) {

            if (sample.label != firstLabel) {
                return false;
            }
        }

        return true;
    }

    public double[] predictProbabilities(double[] features) {

        if (root == null) {
            throw new IllegalStateException(
                    "Train the Decision Tree before prediction.");
        }

        Node current = root;

        while (!current.isLeaf) {

            if (features[current.featureIndex]
                    <= current.threshold) {

                current = current.left;

            } else {

                current = current.right;
            }
        }

        return current.probabilities.clone();
    }

    public int predict(double[] features) {

        double[] probabilities =
                predictProbabilities(features);

        int bestClass = NORMAL;

        for (int i = 1; i < probabilities.length; i++) {

            if (probabilities[i] > probabilities[bestClass]) {
                bestClass = i;
            }
        }

        return bestClass;
    }
}
