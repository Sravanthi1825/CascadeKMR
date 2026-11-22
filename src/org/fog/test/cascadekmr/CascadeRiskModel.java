
package org.fog.test.cascadekmr;

import java.util.ArrayList;
import java.util.List;

/**
 * Estimates direct hazard risk, predicted risk and neighbouring-node
 * cascading risk for the Cascade-KMR algorithm.
 *
 * Risk values are normalized to the range [0, 1].
 */
public class CascadeRiskModel {

    private double severityScale = 10.0;
    private double predictionHorizon = 5.0;
    private double neighbourRadius = 45.0;
    private double cascadeCoupling = 0.35;

    public CascadeRiskModel() {
    }

    public CascadeRiskModel(
            double severityScale,
            double predictionHorizon,
            double neighbourRadius,
            double cascadeCoupling) {

        this.severityScale = Math.max(0.0001, severityScale);
        this.predictionHorizon = Math.max(0.0001, predictionHorizon);
        this.neighbourRadius = Math.max(0.0, neighbourRadius);
        this.cascadeCoupling = clamp(cascadeCoupling);
    }

    public static class RiskProfile {

        public double currentRisk;
        public double predictedRisk;
        public double neighbouringRisk;
        public double cascadingRisk;
        public double combinedRisk;
        public double timeToImpact;

        public RiskProfile(
                double currentRisk,
                double predictedRisk,
                double neighbouringRisk,
                double cascadingRisk,
                double combinedRisk,
                double timeToImpact) {

            this.currentRisk = currentRisk;
            this.predictedRisk = predictedRisk;
            this.neighbouringRisk = neighbouringRisk;
            this.cascadingRisk = cascadingRisk;
            this.combinedRisk = combinedRisk;
            this.timeToImpact = timeToImpact;
        }
    }

    /**
     * Converts the existing hazard risk into a normalized value.
     * The existing HazardModel formula is retained:
     * exp(-lambda * distance) * severity.
     */
    public double calculateCurrentRisk(
            FogNodeCreator.FogNode node,
            HazardModel hazard) {

        if (node == null || hazard == null || !node.isAvailable()) {
            return 1.0;
        }

        double rawRisk = hazard.calculateRisk(node);

        if (!Double.isFinite(rawRisk)) {
            return 1.0;
        }

        return clamp(rawRisk / severityScale);
    }

    /**
     * Estimates risk within the prediction horizon using TTI.
     * As TTI becomes shorter, predicted risk increases.
     */
    public double calculatePredictedRisk(
            double currentRisk,
            double timeToImpact) {

        currentRisk = clamp(currentRisk);

        if (!Double.isFinite(timeToImpact)) {
            return currentRisk;
        }

        if (timeToImpact <= 0.0) {
            return 1.0;
        }

        double urgency = Math.exp(
                -timeToImpact / predictionHorizon
        );

        double predicted = currentRisk
                + (1.0 - currentRisk) * urgency * 0.5;

        return clamp(predicted);
    }

    /**
     * Neighbouring nodes are identified by geographical distance.
     * Their risk values are combined using a weighted probability
     * of at least one neighbouring node causing a cascade.
     */
    public double calculateNeighbouringRisk(
            FogNodeCreator.FogNode node,
            List<FogNodeCreator.FogNode> allNodes,
            HazardModel hazard) {

        if (node == null || allNodes == null || hazard == null) {
            return 0.0;
        }

        double probabilityNoCascade = 1.0;
        boolean neighbourFound = false;

        for (FogNodeCreator.FogNode neighbour : allNodes) {

            if (neighbour == null || neighbour == node) {
                continue;
            }

            double distance = Math.sqrt(
                    Math.pow(node.getX() - neighbour.getX(), 2)
                    + Math.pow(node.getY() - neighbour.getY(), 2)
            );

            if (distance > neighbourRadius) {
                continue;
            }

            neighbourFound = true;

            double neighbourRisk =
                    calculateCurrentRisk(neighbour, hazard);

            double neighbourFailure =
                    clamp(neighbour.getFailureProbability());

            // Combine environmental risk and node failure probability.
            double effectiveRisk = 1.0
                    - (1.0 - neighbourRisk)
                    * (1.0 - neighbourFailure);

            double cascadeProbability =
                    cascadeCoupling * effectiveRisk;

            probabilityNoCascade *=
                    (1.0 - clamp(cascadeProbability));
        }

        if (!neighbourFound) {
            return 0.0;
        }

        return clamp(1.0 - probabilityNoCascade);
    }

    /**
     * Generates all risk values required by Cascade-KMR.
     */
    public RiskProfile evaluate(
            FogNodeCreator.FogNode node,
            List<FogNodeCreator.FogNode> allNodes,
            HazardModel hazard) {

        if (node == null || hazard == null) {
            return new RiskProfile(1, 1, 1, 1, 1, 0);
        }

        double currentRisk =
                calculateCurrentRisk(node, hazard);

        double tti = hazard.calculateTTI(node);

        double predictedRisk =
                calculatePredictedRisk(currentRisk, tti);

        double neighbouringRisk =
                calculateNeighbouringRisk(node, allNodes, hazard);

        double nodeFailure =
                clamp(node.getFailureProbability());

        // Combined risk from predicted hazard, node failure and
        // neighbouring-node cascade exposure.
        double directRisk = 1.0
                - (1.0 - predictedRisk)
                * (1.0 - nodeFailure);

        double combinedRisk = 1.0
                - (1.0 - directRisk)
                * (1.0 - neighbouringRisk);

        double cascadingRisk =
                clamp(combinedRisk - directRisk);

        return new RiskProfile(
                currentRisk,
                predictedRisk,
                neighbouringRisk,
                cascadingRisk,
                clamp(combinedRisk),
                tti
        );
    }

    public List<FogNodeCreator.FogNode> getNeighbours(
            FogNodeCreator.FogNode node,
            List<FogNodeCreator.FogNode> allNodes) {

        List<FogNodeCreator.FogNode> neighbours =
                new ArrayList<FogNodeCreator.FogNode>();

        if (node == null || allNodes == null) {
            return neighbours;
        }

        for (FogNodeCreator.FogNode other : allNodes) {

            if (other == null || other == node) {
                continue;
            }

            double distance = Math.sqrt(
                    Math.pow(node.getX() - other.getX(), 2)
                    + Math.pow(node.getY() - other.getY(), 2)
            );

            if (distance <= neighbourRadius) {
                neighbours.add(other);
            }
        }

        return neighbours;
    }

    public void setPredictionHorizon(double value) {
        if (value > 0) {
            predictionHorizon = value;
        }
    }

    public void setNeighbourRadius(double value) {
        if (value >= 0) {
            neighbourRadius = value;
        }
    }

    public void setCascadeCoupling(double value) {
        cascadeCoupling = clamp(value);
    }

    public void setSeverityScale(double value) {
        if (value > 0) {
            severityScale = value;
        }
    }

    private double clamp(double value) {
        if (!Double.isFinite(value)) {
            return 1.0;
        }

        return Math.max(0.0, Math.min(1.0, value));
    }
}
