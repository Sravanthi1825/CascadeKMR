
package org.fog.test.cascadekmr;

import java.util.ArrayList;
import java.util.List;

public class CascadeKMRController {

    private final CascadeKMRAlgorithm algorithm;
    private final CascadeRiskModel riskModel;

    private final ServiceMigration migration;
    private final ServiceReplication replication;

    private final double requiredCPU;
    private final double requiredRAM;
    private final double requiredBandwidth;
    private final double ttiThreshold;

    private double failoverRecoveryTime = 0.2;
    private double lastFailoverRecoveryTime = 0.0;

    private int migrationCount = 0;
    private int replicationCount = 0;
    private int failoverCount = 0;

    public CascadeKMRController(
            double requiredCPU,
            double requiredRAM,
            double requiredBandwidth,
            double ttiThreshold) {

        this.requiredCPU = requiredCPU;
        this.requiredRAM = requiredRAM;
        this.requiredBandwidth = requiredBandwidth;
        this.ttiThreshold = ttiThreshold;

        algorithm = new CascadeKMRAlgorithm();
        riskModel = new CascadeRiskModel();

        migration = new ServiceMigration();
        replication = new ServiceReplication();

        algorithm.setRiskModel(riskModel);

        algorithm.setResourceRequirements(
                requiredCPU,
                requiredRAM,
                requiredBandwidth,
                ttiThreshold);
    }

    public CascadeKMRAlgorithm getAlgorithm() {
        return algorithm;
    }

    public CascadeRiskModel getRiskModel() {
        return riskModel;
    }

    public void setFailoverRecoveryTime(double value) {
        if (value >= 0) {
            failoverRecoveryTime = value;
        }
    }

    public double getLastFailoverRecoveryTime() {
        return lastFailoverRecoveryTime;
    }

    public int getMigrationCount() {
        return migrationCount;
    }

    public int getReplicationCount() {
        return replicationCount;
    }

    public int getFailoverCount() {
        return failoverCount;
    }

    public CascadeKMRAlgorithm.Decision executeDecision(
            FogNodeCreator.FogNode currentNode,
            List<FogNodeCreator.FogNode> allNodes,
            DroneMobility drone,
            HazardModel hazard,
            double missionValue,
            double simulationTime) {

        lastFailoverRecoveryTime = 0.0;

        if (allNodes == null || allNodes.isEmpty() || hazard == null) {
            return noAction("Fog-node list or hazard model is missing.");
        }

        // ----------------------------------------------
        // 1. Detect primary failure and promote replica
        // ----------------------------------------------

        if (currentNode == null || !currentNode.isAvailable()) {

            FogNodeCreator.FogNode healthyReplica =
                    findHealthyReplica(allNodes, currentNode, hazard);

            if (healthyReplica != null) {

                if (currentNode != null) {
                    currentNode.setServiceHosted(false);
                    currentNode.setReplicaHosted(false);
                }

                healthyReplica.setReplicaHosted(false);
                healthyReplica.setServiceHosted(true);

                lastFailoverRecoveryTime = failoverRecoveryTime;
                failoverCount++;

                CascadeKMRAlgorithm.Decision decision =
                        new CascadeKMRAlgorithm.Decision(
                                "FAILOVER",
                                healthyReplica,
                                Double.NaN,
                                Double.NaN,
                                Double.NaN,
                                algorithm.calculateLatency(healthyReplica));

                decision.reason =
                        "Primary node failed. Healthy replica promoted "
                        + "to primary service.";

                decision.estimatedOverhead = 0.0;

                return decision;
            }

            // ------------------------------------------
            // 2. No replica: find a replacement node
            // ------------------------------------------

            FogNodeCreator.FogNode replacement =
                    findBestReplacement(
                            allNodes,
                            currentNode,
                            hazard);

            if (replacement != null) {

                boolean moved = migration.migrateService(
                        currentNode,
                        replacement,
                        requiredCPU,
                        requiredRAM);

                if (moved) {

                    migrationCount++;
                    failoverCount++;

                    lastFailoverRecoveryTime =
                            failoverRecoveryTime;

                    CascadeKMRAlgorithm.Decision decision =
                            new CascadeKMRAlgorithm.Decision(
                                    "MIGRATE",
                                    replacement,
                                    Double.NaN,
                                    Double.NaN,
                                    Double.NaN,
                                    algorithm.calculateLatency(replacement));

                    decision.reason =
                            "Primary failed and no replica was available. "
                            + "Service migrated to a feasible replacement.";

                    decision.estimatedOverhead = 500.0;

                    return decision;
                }
            }

            return noAction(
                    "Primary node failed. No healthy replica or "
                    + "feasible replacement was found.");
        }

        // ----------------------------------------------
        // 3. Find feasible candidates
        // ----------------------------------------------

        List<FogNodeCreator.FogNode> candidates =
                new ArrayList<FogNodeCreator.FogNode>();

        for (FogNodeCreator.FogNode node : allNodes) {

            if (isFeasible(node, hazard)) {
                candidates.add(node);
            }
        }

        // ----------------------------------------------
        // 4. Execute Cascade-KMR decision
        // ----------------------------------------------

        MissionCriticality mission =
                new MissionCriticality(0.1);

        mission.calculateCriticality(missionValue);

        CascadeKMRAlgorithm.Decision decision =
                algorithm.selectAction(
                        currentNode,
                        candidates,
                        allNodes,
                        drone,
                        hazard,
                        mission,
                        simulationTime);

        if (decision == null) {
            return noAction("Cascade-KMR returned no decision.");
        }

        // ----------------------------------------------
        // 5. Execute migration
        // ----------------------------------------------

        if ("MIGRATE".equals(decision.action)) {

            if (decision.target == null) {
                return noAction("Migration target is missing.");
            }

            boolean moved = migration.migrateService(
                    currentNode,
                    decision.target,
                    requiredCPU,
                    requiredRAM);

            if (moved) {
                migrationCount++;
            } else {
                decision.action = "KEEP";
                decision.target = currentNode;
                decision.reason =
                        "Migration failed resource allocation. "
                        + "Current primary retained.";
            }
        }

        // ----------------------------------------------
        // 6. Execute replication
        // ----------------------------------------------

        else if ("REPLICATE".equals(decision.action)) {

            if (decision.target == null) {
                return noAction("Replication target is missing.");
            }

            if (hasHealthyReplica(allNodes, currentNode)) {

                decision.action = "KEEP";
                decision.target = currentNode;
                decision.reason =
                        "Replication skipped because a healthy "
                        + "replica already exists.";

                return decision;
            }

            boolean copied = replication.replicateService(
                    decision.target,
                    requiredCPU,
                    requiredRAM);

            if (copied) {
                replicationCount++;
            } else {
                decision.action = "KEEP";
                decision.target = currentNode;
                decision.reason =
                        "Replication failed resource allocation. "
                        + "Primary service retained.";
            }
        }

        return decision;
    }

    private boolean isFeasible(
            FogNodeCreator.FogNode node,
            HazardModel hazard) {

        if (node == null || !node.isAvailable()) {
            return false;
        }

        return node.getAvailableCPU() >= requiredCPU
                && node.getAvailableRAM() >= requiredRAM
                && node.getAvailableStorage() >= 0
                && node.getBandwidth() >= requiredBandwidth
                && hazard.calculateTTI(node) > ttiThreshold;
    }

    private FogNodeCreator.FogNode findHealthyReplica(
            List<FogNodeCreator.FogNode> nodes,
            FogNodeCreator.FogNode failedNode,
            HazardModel hazard) {

        FogNodeCreator.FogNode best = null;
        double bestRisk = Double.POSITIVE_INFINITY;

        for (FogNodeCreator.FogNode node : nodes) {

            if (node == null
                    || node == failedNode
                    || !node.isAvailable()
                    || !node.isReplicaHosted()) {
                continue;
            }

            CascadeRiskModel.RiskProfile profile =
                    riskModel.evaluate(node, nodes, hazard);

            if (profile.combinedRisk < bestRisk) {
                bestRisk = profile.combinedRisk;
                best = node;
            }
        }

        return best;
    }

    private FogNodeCreator.FogNode findBestReplacement(
            List<FogNodeCreator.FogNode> nodes,
            FogNodeCreator.FogNode failedNode,
            HazardModel hazard) {

        FogNodeCreator.FogNode best = null;
        double bestRisk = Double.POSITIVE_INFINITY;

        for (FogNodeCreator.FogNode node : nodes) {

            if (node == null
                    || node == failedNode
                    || !isFeasible(node, hazard)) {
                continue;
            }

            double risk =
                    riskModel.evaluate(node, nodes, hazard).combinedRisk;

            if (risk < bestRisk) {
                bestRisk = risk;
                best = node;
            }
        }

        return best;
    }

    private boolean hasHealthyReplica(
            List<FogNodeCreator.FogNode> nodes,
            FogNodeCreator.FogNode primary) {

        for (FogNodeCreator.FogNode node : nodes) {

            if (node != null
                    && node != primary
                    && node.isAvailable()
                    && node.isReplicaHosted()) {
                return true;
            }
        }

        return false;
    }

    private CascadeKMRAlgorithm.Decision noAction(String reason) {

        CascadeKMRAlgorithm.Decision result =
                new CascadeKMRAlgorithm.Decision(
                        "NO_FEASIBLE_ACTION",
                        null,
                        Double.POSITIVE_INFINITY,
                        Double.POSITIVE_INFINITY,
                        Double.POSITIVE_INFINITY,
                        Double.POSITIVE_INFINITY);

        result.reason = reason;

        return result;
    }
}
