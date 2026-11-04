
package org.fog.test.stem.placement;

import java.util.List;

public class GreedyEdgePlacement {

    // Multi-objective optimization weights
    private static final double W_LATENCY = 0.30;
    private static final double W_ENERGY = 0.20;
    private static final double W_CPU = 0.15;
    private static final double W_MEMORY = 0.10;
    private static final double W_SECURITY = 0.25;

    private static final double EPSILON = 0.000001;

    // Represents a fog or cloud node
    public static class FogNode {

        public String name;

        public double totalMips;
        public double availableMips;

        public double totalMemory;
        public double availableMemory;

        public double bandwidthMbps;
        public double propagationDelayMs;

        public double activePower;
        public double networkPower;

        public double trustScore;

        public boolean cloudNode;

        public FogNode(
                String name,
                double totalMips,
                double totalMemory,
                double bandwidthMbps,
                double propagationDelayMs,
                double activePower,
                double networkPower,
                double trustScore,
                boolean cloudNode) {

            this.name = name;

            this.totalMips = totalMips;
            this.availableMips = totalMips;

            this.totalMemory = totalMemory;
            this.availableMemory = totalMemory;

            this.bandwidthMbps = bandwidthMbps;
            this.propagationDelayMs = propagationDelayMs;

            this.activePower = activePower;
            this.networkPower = networkPower;

            this.trustScore = trustScore;
            this.cloudNode = cloudNode;
        }
    }

    // Represents a STEM processing task
    public static class Task {

        public String taskId;

        public double requiredMips;
        public double requiredMemory;

        public double dataSizeMB;
        public double deadlineMs;

        public double minimumTrust;
        public double securityRisk;

        public Task(
                String taskId,
                double requiredMips,
                double requiredMemory,
                double dataSizeMB,
                double deadlineMs,
                double minimumTrust,
                double securityRisk) {

            this.taskId = taskId;
            this.requiredMips = requiredMips;
            this.requiredMemory = requiredMemory;
            this.dataSizeMB = dataSizeMB;
            this.deadlineMs = deadlineMs;
            this.minimumTrust = minimumTrust;
            this.securityRisk = securityRisk;
        }
    }

    public static class PlacementResult {

        public String taskId;
        public String selectedNode;

        public double latencyMs;
        public double energyJoules;
        public double totalCost;

        public String status;

        public PlacementResult(
                String taskId,
                String selectedNode,
                double latencyMs,
                double energyJoules,
                double totalCost,
                String status) {

            this.taskId = taskId;
            this.selectedNode = selectedNode;
            this.latencyMs = latencyMs;
            this.energyJoules = energyJoules;
            this.totalCost = totalCost;
            this.status = status;
        }
    }

    private static class Candidate {

        FogNode node;

        double latency;
        double energy;

        double cpuUtilization;
        double memoryUtilization;

        double securityRisk;
        double cost;
    }

    // Main greedy placement algorithm
    public PlacementResult placeTask(
            Task task,
            List<FogNode> fogNodes) {

        Candidate bestCandidate = null;

        FogNode cloudFallback = null;

        for (FogNode node : fogNodes) {

            if (node.cloudNode) {
                cloudFallback = node;
                continue;
            }

            // Check resource availability
            if (node.availableMips < task.requiredMips
                    || node.availableMemory < task.requiredMemory) {

                continue;
            }

            // Check trust requirement
            if (node.trustScore < task.minimumTrust) {
                continue;
            }

            Candidate candidate =
                    calculateCandidate(task, node);

            // Check deadline constraint
            if (candidate.latency > task.deadlineMs) {
                continue;
            }

            if (bestCandidate == null
                    || candidate.cost < bestCandidate.cost) {

                bestCandidate = candidate;
            }
        }

        // Select the lowest-cost feasible edge node
        if (bestCandidate != null) {

            reserveResources(task, bestCandidate.node);

            return createResult(
                    task,
                    bestCandidate,
                    "EDGE_PLACED"
            );
        }

        // Cloud fallback when no edge node is feasible
        if (cloudFallback != null
                && cloudFallback.availableMips >= task.requiredMips
                && cloudFallback.availableMemory >= task.requiredMemory) {

            Candidate cloudCandidate =
                    calculateCandidate(task, cloudFallback);

            reserveResources(task, cloudFallback);

            return createResult(
                    task,
                    cloudCandidate,
                    "CLOUD_FALLBACK"
            );
        }

        return new PlacementResult(
                task.taskId,
                "NONE",
                0.0,
                0.0,
                Double.POSITIVE_INFINITY,
                "REJECTED_NO_CAPACITY"
        );
    }

    private Candidate calculateCandidate(
            Task task,
            FogNode node) {

        Candidate candidate = new Candidate();

        candidate.node = node;

        // Processing time in milliseconds
        double processingTime =
                (task.requiredMips / node.totalMips) * 1000.0;

        // Estimated queue waiting time
        double currentCpuUtilization =
                1.0 - node.availableMips / node.totalMips;

        double queueDelay =
                currentCpuUtilization * processingTime;

        // Transmission time
        double transmissionTime =
                (task.dataSizeMB * 8.0
                / node.bandwidthMbps) * 1000.0;

        // Total latency
        candidate.latency =
                queueDelay
                + transmissionTime
                + node.propagationDelayMs
                + processingTime;

        // Energy calculation
        double processingSeconds =
                processingTime / 1000.0;

        double transmissionSeconds =
                transmissionTime / 1000.0;

        candidate.energy =
                node.activePower * processingSeconds
                + node.networkPower * transmissionSeconds;

        // Resource utilization after placement
        candidate.cpuUtilization =
                (node.totalMips - node.availableMips
                + task.requiredMips) / node.totalMips;

        candidate.memoryUtilization =
                (node.totalMemory - node.availableMemory
                + task.requiredMemory) / node.totalMemory;

        // Security risk based on node trust and task risk
        candidate.securityRisk =
                (1.0 - node.trustScore)
                * (0.5 + 0.5 * task.securityRisk);

        // Normalize individual objectives
        double normalizedLatency =
                clamp(candidate.latency
                / Math.max(task.deadlineMs, EPSILON));

        double normalizedEnergy =
                clamp(candidate.energy / 100.0);

        double normalizedCPU =
                clamp(candidate.cpuUtilization);

        double normalizedMemory =
                clamp(candidate.memoryUtilization);

        double normalizedSecurity =
                clamp(candidate.securityRisk);

        // Multi-objective cost function
        candidate.cost =
                W_LATENCY * normalizedLatency
                + W_ENERGY * normalizedEnergy
                + W_CPU * normalizedCPU
                + W_MEMORY * normalizedMemory
                + W_SECURITY * normalizedSecurity;

        return candidate;
    }

    private void reserveResources(
            Task task,
            FogNode node) {

        node.availableMips -= task.requiredMips;
        node.availableMemory -= task.requiredMemory;
    }

    private PlacementResult createResult(
            Task task,
            Candidate candidate,
            String status) {

        return new PlacementResult(
                task.taskId,
                candidate.node.name,
                candidate.latency,
                candidate.energy,
                candidate.cost,
                status
        );
    }

    private double clamp(double value) {

        if (value < 0.0) {
            return 0.0;
        }

        if (value > 1.0) {
            return 1.0;
        }

        return value;
    }
}
