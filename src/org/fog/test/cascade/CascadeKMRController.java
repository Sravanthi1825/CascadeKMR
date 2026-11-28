package org.fog.test.cascade;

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

    // Prevent identical node-selection summaries from being printed repeatedly.
    private String lastPrintedSelectionKey = null;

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

            return noAction(

                    "Fog-node list or hazard model is missing.");

        }

        // =================================================

        // 1. DETECT PRIMARY NODE FAILURE

        // =================================================

        if (currentNode == null || !currentNode.isAvailable()) {

            System.out.println("\nPRIMARY NODE FAILURE DETECTED");

            // First check for an existing healthy replica.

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

                        "Primary node failed. Existing healthy replica "

                        + "promoted to primary service.";

                decision.estimatedOverhead = 0.0;

                System.out.println(

                        "ACTION: FAILOVER -> "

                        + healthyReplica.getName());

                printSelectionSummary(decision, allNodes, hazard);
                return decision;

            }

            // =================================================

            // 2. NO EXISTING REPLICA: FIND RECOVERY TARGET

            // =================================================

            FogNodeCreator.FogNode replacement =

                    findBestReplacement(

                            allNodes,

                            currentNode,

                            hazard);

            if (replacement == null) {

                return noAction(

                        "Primary failed. No feasible recovery node found.");

            }

            // =================================================

            // 3. CALCULATE MIGRATION AND REPLICATION COSTS

            // =================================================

            CascadeRiskModel.RiskProfile targetProfile =

                    riskModel.evaluate(replacement, allNodes, hazard);

            double targetLatency =

                    algorithm.calculateLatency(replacement);

            double targetRisk = targetProfile.combinedRisk;

            double transferTime =

                    500.0 / replacement.getBandwidth();

            double distanceCost = drone == null

                    ? 0.0

                    : drone.getDistance(replacement) / 100.0;

            // Cost model uses the existing algorithm parameters.

            double migrationCost =

                    0.5
                    + 0.5 * 0.2
                    + transferTime
                    + targetLatency / 100.0
                    + distanceCost
                    + 2.0 * targetRisk * 0.5;

            double replicationCost =
                    0.5
                    + 0.5 * 0.15
                    + 0.10
                    + 2.0 * targetRisk * 0.5;

            // =================================================

            // 4. CHECK TARGET RESOURCES

            // =================================================

            boolean enoughResources =

                    replacement.getAvailableCPU() >= requiredCPU

                    && replacement.getAvailableRAM() >= requiredRAM

                    && replacement.getBandwidth() >= requiredBandwidth;

            System.out.println("RECOVERY TARGET: "

                    + replacement.getName());

            System.out.println("Migration Cost: " + migrationCost);

            System.out.println("Replication Cost: " + replicationCost);

            // =================================================

            // 5. CHOOSE REPLICATION IF ITS COST IS LOWER

            // =================================================

            if (enoughResources && replicationCost < migrationCost) {

                System.out.println(

                        "SELECTED ACTION: REPLICATION");

                boolean copied = replication.replicateService(

                        replacement,

                        requiredCPU,

                        requiredRAM);

                if (copied) {

                    // Promote the newly created replica.

                    replacement.setReplicaHosted(false);

                    replacement.setServiceHosted(true);

                    replicationCount++;

                    failoverCount++;

                    lastFailoverRecoveryTime = failoverRecoveryTime;

                    CascadeKMRAlgorithm.Decision decision =

                            new CascadeKMRAlgorithm.Decision(

                                    "REPLICATE",

                                    replacement,

                                    Double.NaN,

                                    migrationCost,

                                    replicationCost,

                                    targetLatency);

                    decision.reason =

                            "Primary failed. Replication selected "

                            + "because its estimated cost is lower.";

                    decision.estimatedOverhead = 500.0;

                    System.out.println(

                            "REPLICATION SUCCESSFUL -> "

                            + replacement.getName());

                    printSelectionSummary(decision, allNodes, hazard);
                return decision;

                }

                System.out.println(

                        "Replication failed. Trying migration.");

            }

            // =================================================

            // 6. OTHERWISE CHOOSE MIGRATION

            // =================================================

            System.out.println(

                    "SELECTED ACTION: MIGRATION");

            boolean moved = migration.migrateService(

                    currentNode,

                    replacement,

                    requiredCPU,

                    requiredRAM);

            if (moved) {

                migrationCount++;

                failoverCount++;

                lastFailoverRecoveryTime = failoverRecoveryTime;

                CascadeKMRAlgorithm.Decision decision =

                        new CascadeKMRAlgorithm.Decision(

                                "MIGRATE",

                                replacement,

                                Double.NaN,

                                migrationCost,

                                replicationCost,

                                targetLatency);

                decision.reason =

                        "Primary failed. Migration selected as the "

                        + "lower-cost or available recovery option.";

                decision.estimatedOverhead = 500.0;

                System.out.println(

                        "MIGRATION SUCCESSFUL -> "

                        + replacement.getName());

                printSelectionSummary(decision, allNodes, hazard);
                return decision;

            }

            return noAction(

                    "Primary failed. Both replication and migration failed.");

        }

        // =================================================

        // 7. FIND FEASIBLE CANDIDATE NODES

        // =================================================

List<FogNodeCreator.FogNode> candidates =

        new ArrayList<FogNodeCreator.FogNode>();

for (FogNodeCreator.FogNode node : allNodes) {

    if (isFeasible(node, hazard)) {

        candidates.add(node);

    }

}

// =================================================

// 8. EXECUTE NORMAL CASCADE-KMR DECISION

        // =================================================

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

            return noAction(

                    "Cascade-KMR returned no decision.");

        }

        // =================================================

        // 9. EXECUTE NORMAL MIGRATION

        // =================================================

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

        // =================================================

        // 10. EXECUTE NORMAL REPLICATION

        // =================================================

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

                printSelectionSummary(decision, allNodes, hazard);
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

        printSelectionSummary(decision, allNodes, hazard);
                return decision;

    }

    // =================================================
    // PRINT FINAL NODE SELECTION
    // =================================================

    private void printSelectionSummary(
            CascadeKMRAlgorithm.Decision decision,
            List<FogNodeCreator.FogNode> allNodes,
            HazardModel hazard) {

        StringBuilder selectionKey = new StringBuilder();

        String primaryName = "NONE";
        for (FogNodeCreator.FogNode node : allNodes) {
            if (node != null && node.isServiceHosted()) {
                primaryName = node.getName();
                break;
            }
        }

        selectionKey.append(primaryName).append('|')
                .append(decision == null ? "NONE" : decision.action).append('|')
                .append(decision == null || decision.target == null
                        ? "NONE" : decision.target.getName()).append('|')
                .append(decision == null ? "NONE" : decision.reason);

        for (FogNodeCreator.FogNode node : allNodes) {
            if (node == null) {
                continue;
            }
            selectionKey.append('|')
                    .append(node.getName()).append(':')
                    .append(node.isAvailable()).append(':')
                    .append(node.getFailureProbability()).append(':')
                    .append(node.isServiceHosted()).append(':')
                    .append(node.isReplicaHosted());
        }

        String currentSelectionKey = selectionKey.toString();
        if (currentSelectionKey.equals(lastPrintedSelectionKey)) {
            return;
        }
        lastPrintedSelectionKey = currentSelectionKey;


        System.out.println();
        System.out.println("==========================================================================");
        System.out.println("                     REPLICATION AND NODE SELECTION");
        System.out.println("==========================================================================");

        String primaryName1 = "NONE";
        for (FogNodeCreator.FogNode node : allNodes) {
            if (node != null && node.isServiceHosted()) {
                primaryName1 = node.getName();
                break;
            }
        }

        System.out.println("CURRENT PRIMARY NODE : " + primaryName1);
        System.out.println("SELECTED ACTION      : "
                + (decision == null ? "NONE" : decision.action));
        System.out.println("SELECTED NODE        : "
                + (decision == null || decision.target == null
                        ? "NONE"
                        : decision.target.getName()));
        System.out.println("DECISION REASON      : "
                + (decision == null || decision.reason == null
                        ? "Not available"
                        : decision.reason));

        System.out.println();
        System.out.printf("%-8s %-12s %-14s %-12s %-10s %-10s%n",
                "NODE", "AVAILABLE", "FAILURE RISK",
                "PRIMARY", "REPLICA", "FEASIBLE");
        System.out.println("--------------------------------------------------------------------------");

        for (FogNodeCreator.FogNode node : allNodes) {
            if (node == null) {
                continue;
            }

            System.out.printf("%-8s %-12s %-14.2f %-12s %-10s %-10s%n",
                    node.getName(),
                    node.isAvailable() ? "YES" : "NO",
                    node.getFailureProbability(),
                    node.isServiceHosted() ? "YES" : "NO",
                    node.isReplicaHosted() ? "YES" : "NO",
                    isFeasible(node, hazard) ? "YES" : "NO");
        }

        System.out.println("==========================================================================");
        System.out.println();
    }

    // =================================================

    // CHECK NODE FEASIBILITY

    // =================================================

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

    // =================================================

    // FIND HEALTHY REPLICA

    // =================================================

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

    // =================================================

    // FIND BEST REPLACEMENT NODE

    // =================================================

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

    // =================================================

    // CHECK WHETHER A HEALTHY REPLICA EXISTS

    // =================================================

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

    // =================================================

    // NO FEASIBLE ACTION

    // =================================================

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
