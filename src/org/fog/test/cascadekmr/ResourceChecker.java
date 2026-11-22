
package org.fog.test.cascadekmr;

import java.util.ArrayList;
import java.util.List;

public class ResourceChecker {

    private double requiredCPU;
    private double requiredRAM;
    private double requiredBandwidth;
    private double requiredStorage;
    private double ttiThreshold;

    public ResourceChecker(double requiredCPU,
                           double requiredRAM,
                           double requiredBandwidth,
                           double ttiThreshold) {

        this.requiredCPU = requiredCPU;
        this.requiredRAM = requiredRAM;
        this.requiredBandwidth = requiredBandwidth;
        this.requiredStorage = 0;
        this.ttiThreshold = ttiThreshold;
    }

    public void setRequiredStorage(double storage) {
        requiredStorage = storage;
    }

    public boolean isFeasible(
            FogNodeCreator.FogNode node,
            HazardModel hazard) {

        if (node == null || !node.isAvailable()) {
            return false;
        }

        if (node.getAvailableCPU() < requiredCPU ||
            node.getAvailableRAM() < requiredRAM ||
            node.getAvailableStorage() < requiredStorage ||
            node.getBandwidth() < requiredBandwidth) {
            return false;
        }

        double tti = hazard.calculateTTI(node);

        return tti > ttiThreshold;
    }

    public List<FogNodeCreator.FogNode> findCandidates(
            List<FogNodeCreator.FogNode> nodes,
            HazardModel hazard) {

        List<FogNodeCreator.FogNode> candidates =
                new ArrayList<>();

        for (FogNodeCreator.FogNode node : nodes) {

            if (isFeasible(node, hazard)) {
                candidates.add(node);
            }
        }

        return candidates;
    }

    public void displayCandidates(
            List<FogNodeCreator.FogNode> candidates) {

        System.out.println("\nFeasible Fog Nodes:");

        if (candidates.isEmpty()) {
            System.out.println("No feasible nodes found.");
            return;
        }

        for (FogNodeCreator.FogNode node : candidates) {
            System.out.println(
                node.getName() +
                " | CPU available: " + node.getAvailableCPU() +
                " | RAM available: " + node.getAvailableRAM() +
                " | Bandwidth: " + node.getBandwidth());
        }
    }
}
