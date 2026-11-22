package org.fog.test.cascadekmr;

import java.util.ArrayList;

import java.util.List;

import java.util.Random;

public class CascadeKMRMain {

    private static final int TASKS_PER_RUN = 100;

    private static final int NUMBER_OF_SEEDS = 10;

    private static final double TIME_STEP = 1.0;

    private static final double SLA_LATENCY = 100.0;

    private static final double REQUIRED_CPU = 1000;

    private static final double REQUIRED_RAM = 1024;

    private static final double REQUIRED_BANDWIDTH = 500;

    private static final double MODULE_SIZE = 500;

    private static final double FAILOVER_TIME = 0.2;

    private static final String[] APPROACHES = {

        "STATIC PLACEMENT",

        "MIGRATION ONLY",

        "REPLICATION ONLY",

        "REACTIVE KMR",

        "CASCADE-KMR"

    };

    private static final String[] SCENARIOS = {

        "S1 - NORMAL OPERATION",

        "S2 - HIGH MOBILITY",

        "S3 - HAZARD ESCALATION",

        "S4 - FOG NODE FAILURE",

        "S5 - NETWORK CONGESTION"

    };

    private static class Task {

        double dataSize;

        double cpuLength;

        double deadline;

        Task(double dataSize, double cpuLength, double deadline) {

            this.dataSize = dataSize;

            this.cpuLength = cpuLength;

            this.deadline = deadline;

        }

    }

    // =================================================

    // AGGREGATE RESULTS OVER THE RANDOM SEEDS

    // =================================================

    private static class Aggregate {

        double completion;

        double attemptedLatency;

        double successfulLatency;

        double p95Latency;

        double availability;

        double slaViolation;

        double migrationCount;

        double replicationCount;

        double migrationOverhead;

        double replicationOverhead;

        double energyConsumption;

        double communicationCost;

        double cpuUtilization;

        double ramUtilization;

        double activeHazardRisk;

        double failoverRecoveryTime;

        int attemptedSamples;

        int successfulSamples;

        int p95Samples;

        int cpuSamples;

        int ramSamples;

        int riskSamples;

        int recoverySamples;

        int cascadingFailuresPrevented;

        boolean hasCascadingComparison;

        int runs;

        void add(PerformanceMetrics metrics) {

            completion += metrics.getTaskCompletionRate();

            availability += metrics.getAvailability();

            slaViolation += metrics.getSLAViolationRate();

            double value = metrics.getAverageAttemptedLatency();

            if (Double.isFinite(value)) {

                attemptedLatency += value;

                attemptedSamples++;

            }

            value = metrics.getAverageSuccessfulLatency();

            if (Double.isFinite(value)) {

                successfulLatency += value;

                successfulSamples++;

            }

            value = metrics.getP95Latency();

            if (Double.isFinite(value)) {

                p95Latency += value;

                p95Samples++;

            }

            migrationCount += metrics.getMigrationCount();

            replicationCount += metrics.getReplicationCount();

            migrationOverhead += metrics.getMigrationOverhead();

            replicationOverhead += metrics.getReplicationOverhead();

            energyConsumption += metrics.getEnergyConsumption();

            communicationCost += metrics.getCommunicationCost();

            value = metrics.getAverageCPUUtilization();

            if (Double.isFinite(value)) {

                cpuUtilization += value;

                cpuSamples++;

            }

            value = metrics.getAverageRAMUtilization();

            if (Double.isFinite(value)) {

                ramUtilization += value;

                ramSamples++;

            }

            value = metrics.getAverageActiveHazardRisk();

            if (Double.isFinite(value)) {

                activeHazardRisk += value;

                riskSamples++;

            }

            value = metrics.getAverageFailoverRecoveryTime();

            if (Double.isFinite(value)) {

                failoverRecoveryTime += value;

                recoverySamples++;

            }

            if (metrics.getCascadingFailuresPrevented() >= 0) {

                cascadingFailuresPrevented +=

                        metrics.getCascadingFailuresPrevented();

                hasCascadingComparison = true;

            }

            runs++;

        }

        void print(String approach, String scenario) {

            System.out.println();

            System.out.println("================================================");

            System.out.println("APPROACH: " + approach);

            System.out.println("SCENARIO: " + scenario);

            System.out.println("AVERAGE OVER " + runs + " SEEDS");

            System.out.println("================================================");

            System.out.printf(

                    "Task Completion Rate: %.2f%%%n",

                    completion / runs);

            printAverage(

                    "Average Attempted Latency",

                    attemptedLatency,

                    attemptedSamples);

            printAverage(

                    "Average Successful Latency",

                    successfulLatency,

                    successfulSamples);

            printAverage(

                    "P95 Latency",

                    p95Latency,

                    p95Samples);

            System.out.printf(

                    "Availability: %.2f%%%n",

                    availability / runs);

            System.out.printf(

                    "SLA Violation Rate: %.2f%%%n",

                    slaViolation / runs);

            System.out.printf(

                    "Migration Count: %.2f%n",

                    migrationCount / runs);

            System.out.printf(

                    "Replication Count: %.2f%n",

                    replicationCount / runs);

            System.out.printf(

                    "Migration Overhead: %.4f%n",

                    migrationOverhead / runs);

            System.out.printf(

                    "Replication Overhead: %.4f%n",

                    replicationOverhead / runs);

            System.out.printf(

                    "Energy Consumption: %.4f%n",

                    energyConsumption / runs);

            System.out.printf(

                    "Communication Cost: %.4f%n",

                    communicationCost / runs);

            printAverage(

                    "Average CPU Utilization (%)",

                    cpuUtilization,

                    cpuSamples);

            printAverage(

                    "Average RAM Utilization (%)",

                    ramUtilization,

                    ramSamples);

            printAverage(

                    "Average Active Hazard Risk",

                    activeHazardRisk,

                    riskSamples);

            printAverage(

                    "Average Failover Recovery Time",

                    failoverRecoveryTime,

                    recoverySamples);

            if (hasCascadingComparison) {

                System.out.println(

                        "Cascading Failures Prevented: "

                        + cascadingFailuresPrevented);

            } else {

                System.out.println(

                        "Cascading Failures Prevented: N/A "

                        + "(failure comparison not configured)");

            }

        }

        private void printAverage(

                String label,

                double total,

                int samples) {

            if (samples == 0) {

                System.out.println(label + ": N/A");

            } else {

                System.out.printf(

                        "%s: %.4f%n",

                        label,

                        total / samples);

            }

        }

    }

    // =================================================

    // MAIN

    // =================================================

    public static void main(String[] args) {

        Aggregate[][] results =

                new Aggregate[APPROACHES.length][SCENARIOS.length];

        for (int a = 0; a < APPROACHES.length; a++) {

            for (int s = 0; s < SCENARIOS.length; s++) {

                results[a][s] = new Aggregate();

            }

        }

        System.out.println("================================================");

        System.out.println(" CASCADE-KMR EXPERIMENTAL COMPARISON");

        System.out.println("================================================");

        System.out.println("Approaches: " + APPROACHES.length);

        System.out.println("Scenarios: " + SCENARIOS.length);

        System.out.println("Tasks per run: " + TASKS_PER_RUN);

        System.out.println("Independent seeds: " + NUMBER_OF_SEEDS);

        System.out.println(

                "Total experimental runs: "

                + APPROACHES.length

                * SCENARIOS.length

                * NUMBER_OF_SEEDS);

        for (int scenario = 0;

                scenario < SCENARIOS.length;

                scenario++) {

            for (int seed = 1;

                    seed <= NUMBER_OF_SEEDS;

                    seed++) {

                // Common workload for all approaches

                // in this scenario and seed.

                Task[] workload =

                        generateWorkload(seed, scenario);

                for (int approach = 0;

                        approach < APPROACHES.length;

                        approach++) {

                    boolean printTrace = seed == 1;

                    PerformanceMetrics metrics =

                            runExperiment(

                                    approach,

                                    scenario,

                                    seed,

                                    workload,

                                    printTrace);

                    results[approach][scenario].add(metrics);

                    if (printTrace) {

                        System.out.println();

                        System.out.println(

                                "INDIVIDUAL RUN PERFORMANCE SUMMARY");

                        metrics.displayMetrics();

                    }

                }

            }

        }

        // Final average results

        System.out.println();

        System.out.println("================================================");

        System.out.println("FINAL COMPARISON");

        System.out.println("MEAN RESULTS ACROSS 10 SEEDS");

        System.out.println("================================================");

        for (int scenario = 0;

                scenario < SCENARIOS.length;

                scenario++) {

            System.out.println();

            System.out.println("SCENARIO: " + SCENARIOS[scenario]);

            for (int approach = 0;

                    approach < APPROACHES.length;

                    approach++) {

                results[approach][scenario].print(

                        APPROACHES[approach],

                        SCENARIOS[scenario]);

            }

        }

        System.out.println();

        System.out.println("ALL EXPERIMENTS COMPLETED.");

    }

    // =================================================

    // WORKLOAD GENERATION

    // =================================================

    private static Task[] generateWorkload(

            int seed,

            int scenario) {

        Random random = new Random(

                1000L + seed * 100L + scenario);

        Task[] tasks = new Task[TASKS_PER_RUN];

        for (int i = 0; i < TASKS_PER_RUN; i++) {

            double dataSize =

                    400 + random.nextDouble() * 200;

            double cpuLength =

                    800 + random.nextDouble() * 400;

            tasks[i] = new Task(

                    dataSize,

                    cpuLength,

                    SLA_LATENCY);

        }

        return tasks;

    }

    // =================================================

    // RUN ONE EXPERIMENT

    // =================================================

    private static PerformanceMetrics runExperiment(

            int approach,

            int scenario,

            int seed,

            Task[] workload,

            boolean printTrace) {

        List<FogNodeCreator.FogNode> nodes =

                FogNodeCreator.createFogNodes();

        FogNodeCreator.FogNode currentNode =

                findPrimary(nodes);

        DroneMobility drone = createDrone(scenario);

        HazardModel hazard = createHazard(scenario);

        configureScenario(nodes, scenario);

        CascadeKMRController controller =

                new CascadeKMRController(

                        REQUIRED_CPU,

                        REQUIRED_RAM,

                        REQUIRED_BANDWIDTH,

                        5.0);

        controller.setFailoverRecoveryTime(FAILOVER_TIME);

        controller.getAlgorithm().setServiceParameters(

                500, 1000, MODULE_SIZE, 500, 500);

        controller.getAlgorithm().setLatencyParameters(

                5.0, SLA_LATENCY);

        controller.getAlgorithm().setDecisionThresholds(

                0.28, 0.55, 0.75);

        ServiceMigration migration =

                new ServiceMigration();

        ServiceReplication replication =

                new ServiceReplication();

        PerformanceMetrics metrics =

                new PerformanceMetrics();

        boolean failureInjected = false;

        if (printTrace) {

            printHeader(

                    SCENARIOS[scenario],

                    APPROACHES[approach],

                    seed);

        }

        for (int step = 1;

                step <= TASKS_PER_RUN;

                step++) {

            double simulationTime = step * TIME_STEP;

            drone.updatePosition(TIME_STEP);

            hazard.updatePosition(simulationTime);

            // S4: Fixed physical failure event.
           // F1 fails at step 40 for every approach and seed.
           if (scenario == 3
                   && step == 40
                   && !failureInjected) {

               FogNodeCreator.FogNode failedNode = null;

               for (FogNodeCreator.FogNode node : nodes) {
                   if (node != null && "F1".equals(node.getName())) {
                       failedNode = node;
                       break;
                   }
               }

               if (failedNode != null) {
                   failedNode.setAvailable(false);
                   failedNode.setFailureProbability(1.0);
               }

               failureInjected = true;

               if (printTrace) {
                   System.out.println("WARNING: FIXED FOG NODE FAILURE - F1");
                   System.out.println("Current service node: "
                           + (currentNode == null
                               ? "NONE"
                               : currentNode.getName()));
               }
           }

            Task task = workload[step - 1];

            CascadeKMRAlgorithm.Decision decision =

                    new CascadeKMRAlgorithm.Decision(

                            "KEEP",

                            currentNode,

                            0.0,

                            0.0,

                            0.0,

                            Double.POSITIVE_INFINITY);

            decision.reason = "Default KEEP action.";

            boolean recoveredThisStep = false;

            double recoveryDuration = 0.0;

            // -----------------------------------------

            // CASCADE-KMR

            // -----------------------------------------

            if (approach == 4) {

                // Remember whether the service node was already failed
                // before the controller selected an action.
                boolean primaryFailedBeforeDecision =
                        currentNode == null || !currentNode.isAvailable();

                controller.getAlgorithm().setServiceParameters(
                        task.dataSize,
                        task.cpuLength,
                        MODULE_SIZE,
                        MODULE_SIZE,
                        MODULE_SIZE);

                decision = controller.executeDecision(
                        currentNode,
                        nodes,
                        drone,
                        hazard,
                        8.0,
                        simulationTime);

                if ("MIGRATE".equals(decision.action)
                        && decision.target != null) {

                    if (currentNode != decision.target) {
                        metrics.recordMigration(MODULE_SIZE);
                    }

                    currentNode = decision.target;

                    // A migration is a failover only if it replaces
                    // a primary that had already failed.
                    if (primaryFailedBeforeDecision) {
                        recoveredThisStep = true;

                        recoveryDuration =
                                controller.getLastFailoverRecoveryTime();

                        if (recoveryDuration <= 0.0) {
                            recoveryDuration = FAILOVER_TIME;
                        }

                        metrics.recordFailover(recoveryDuration);
                    }
                }
                else if ("REPLICATE".equals(decision.action)
                        && decision.target != null) {

                    metrics.recordReplication(MODULE_SIZE);
                }
                else if ("FAILOVER".equals(decision.action)
                        && decision.target != null) {

                    currentNode = decision.target;
                    recoveredThisStep = true;

                    recoveryDuration =
                            controller.getLastFailoverRecoveryTime();

                    if (recoveryDuration <= 0.0) {
                        recoveryDuration = FAILOVER_TIME;
                    }

                    metrics.recordFailover(recoveryDuration);
                }
            }

            // -----------------------------------------

            // STATIC PLACEMENT

            // -----------------------------------------

            else if (approach == 0) {

                decision.action = "KEEP";

                decision.target = currentNode;

                decision.reason =

                        "Static placement retains the original node.";

            }

            // -----------------------------------------

            // MIGRATION ONLY

            // -----------------------------------------

            else if (approach == 1) {

                if (currentNode == null

                        || !currentNode.isAvailable()) {

                    FogNodeCreator.FogNode target =

                            findBestTarget(

                                    nodes,

                                    currentNode,

                                    hazard,

                                    task);

                    if (target != null) {

                        boolean moved = migration.migrateService(

                                currentNode,

                                target,

                                REQUIRED_CPU,

                                REQUIRED_RAM);

                        if (moved) {

                            currentNode = target;

                            metrics.recordMigration(MODULE_SIZE);

                            recoveredThisStep = true;

                            recoveryDuration = FAILOVER_TIME;

                            metrics.recordFailover(recoveryDuration);

                            decision.action = "MIGRATE";

                            decision.target = target;

                            decision.reason =

                                    "Failed primary replaced through migration.";

                        }

                    }

                }

                else if (calculateLatency(currentNode, task)

                        > SLA_LATENCY) {

                    FogNodeCreator.FogNode target =

                            findBestTarget(

                                    nodes,

                                    currentNode,

                                    hazard,

                                    task);

                    if (target != null) {

                        boolean moved = migration.migrateService(

                                currentNode,

                                target,

                                REQUIRED_CPU,

                                REQUIRED_RAM);

                        if (moved) {

                            currentNode = target;

                            metrics.recordMigration(MODULE_SIZE);

                            decision.action = "MIGRATE";

                            decision.target = target;

                            decision.reason =

                                    "Latency exceeded SLA; service migrated.";

                        }

                    }

                }

            }

            // -----------------------------------------

            // REPLICATION ONLY

            // -----------------------------------------

            else if (approach == 2) {

                if (currentNode != null

                        && currentNode.isAvailable()

                        && !hasReplica(nodes, currentNode)) {

                    FogNodeCreator.FogNode target =

                            findBestTarget(

                                    nodes,

                                    currentNode,

                                    hazard,

                                    task);

                    if (target != null) {

                        boolean copied = replication.replicateService(

                                target,

                                REQUIRED_CPU,

                                REQUIRED_RAM);

                        if (copied) {

                            metrics.recordReplication(MODULE_SIZE);

                            decision.action = "REPLICATE";

                            decision.target = target;

                            decision.reason =

                                    "Replication-only baseline created a backup.";

                        }

                    }

                }

                if (currentNode == null

                        || !currentNode.isAvailable()) {

                    FogNodeCreator.FogNode replica =

                            findReplica(nodes, currentNode);

                    if (replica != null) {

                        promoteReplica(currentNode, replica);

                        currentNode = replica;

                        recoveredThisStep = true;

                        recoveryDuration = FAILOVER_TIME;

                        metrics.recordFailover(recoveryDuration);

                        decision.action = "FAILOVER";

                        decision.target = replica;

                        decision.reason =

                                "Primary failed; existing replica promoted.";

                    }

                }

            }

            // -----------------------------------------

            // REACTIVE KMR

            // -----------------------------------------

            else if (approach == 3) {

                if (currentNode == null

                        || !currentNode.isAvailable()) {

                    FogNodeCreator.FogNode replica =

                            findReplica(nodes, currentNode);

                    if (replica != null) {

                        promoteReplica(currentNode, replica);

                        currentNode = replica;

                        recoveredThisStep = true;

                        recoveryDuration = FAILOVER_TIME;

                        metrics.recordFailover(recoveryDuration);

                        decision.action = "FAILOVER";

                        decision.target = replica;

                        decision.reason =

                                "Reactive recovery promoted a replica.";

                    }

                    else {

                        FogNodeCreator.FogNode target =

                                findBestTarget(

                                        nodes,

                                        currentNode,

                                        hazard,

                                        task);

                        if (target != null) {

                            boolean moved = migration.migrateService(

                                    currentNode,

                                    target,

                                    REQUIRED_CPU,

                                    REQUIRED_RAM);

                            if (moved) {

                                currentNode = target;

                                metrics.recordMigration(MODULE_SIZE);

                                recoveredThisStep = true;

                                recoveryDuration = FAILOVER_TIME;

                                metrics.recordFailover(recoveryDuration);

                                decision.action = "MIGRATE";

                                decision.target = target;

                                decision.reason =

                                        "No replica available; reactive migration used.";

                            }

                        }

                    }

                }

                else {

                    double latency =

                            calculateLatency(currentNode, task);

                    double risk =

                            normalizedRisk(currentNode, hazard);

                    boolean trigger =

                            latency > SLA_LATENCY * 0.90

                            || risk > 0.40

                            || currentNode.getFailureProbability() > 0.50;

                    if (trigger) {

                        FogNodeCreator.FogNode target =

                                findBestTarget(

                                        nodes,

                                        currentNode,

                                        hazard,

                                        task);

                        if (target != null

                                && calculateLatency(target, task) < latency) {

                            boolean moved = migration.migrateService(

                                    currentNode,

                                    target,

                                    REQUIRED_CPU,

                                    REQUIRED_RAM);

                            if (moved) {

                                currentNode = target;

                                metrics.recordMigration(MODULE_SIZE);

                                decision.action = "MIGRATE";

                                decision.target = target;

                                decision.reason =

                                        "Reactive threshold crossed; "

                                        + "lower-latency destination selected.";

                            }

                        }

                    } else {

                        decision.action = "KEEP";

                        decision.target = currentNode;

                        decision.reason =

                                "Reactive thresholds not crossed.";

                    }

                }

            }

            // -----------------------------------------

            // TASK EXECUTION

            // -----------------------------------------

            double latency =

                    calculateLatency(currentNode, task);

            boolean serviceAvailable =

                    currentNode != null

                    && currentNode.isAvailable();

            boolean completed =

                    serviceAvailable

                    && Double.isFinite(latency)

                    && latency <= task.deadline;

            metrics.recordTask(

                    latency,

                    task.deadline,

                    completed);

            metrics.checkSLAViolation(

                    latency,

                    task.deadline);

            if (recoveredThisStep) {

                double outage =

                        Math.min(TIME_STEP, recoveryDuration);

                metrics.recordServiceAvailability(

                        outage,

                        false);

                metrics.recordServiceAvailability(

                        TIME_STEP - outage,

                        true);

            } else {

                metrics.recordServiceAvailability(

                        TIME_STEP,

                        serviceAvailable);

            }

            // -----------------------------------------

            // RESOURCE, ENERGY AND RISK METRICS

            // -----------------------------------------

            if (serviceAvailable) {

                metrics.recordActiveHazardRisk(

                        normalizedRisk(currentNode, hazard));

                metrics.recordResourceUtilization(

                        currentNode.getCPUUtilization(),

                        currentNode.getRAMUtilization());

            }

            if (Double.isFinite(latency)) {

                // Prototype energy model, not measured joules.

                metrics.recordEnergy(0.01);

                // Prototype communication-cost unit.

                metrics.recordCommunicationCost(

                        task.dataSize / 10000.0);

            }

            // -----------------------------------------

            // TRACE

            // -----------------------------------------

            if (printTrace) {

                if (approach != 4

                        && currentNode != null

                        && currentNode.isAvailable()) {

                    CascadeRiskModel.RiskProfile profile =

                            new CascadeRiskModel().evaluate(

                                    currentNode,

                                    nodes,

                                    hazard);

                    decision.currentRisk = profile.currentRisk;

                    decision.predictedRisk = profile.predictedRisk;

                    decision.neighbouringRisk =

                            profile.neighbouringRisk;

                    decision.cascadingRisk = profile.cascadingRisk;

                    decision.combinedRisk = profile.combinedRisk;

                    decision.timeToImpact = profile.timeToImpact;

                }

                printStep(

                        step,

                        currentNode,

                        decision,

                        latency,

                        completed,

                        hazard);

            }

        }

        if (printTrace) {

            System.out.println("END OF EXPERIMENT");

        }

        return metrics;

    }

    // =================================================

    // SCENARIO CONFIGURATION

    // =================================================

    private static DroneMobility createDrone(int scenario) {

        double speed = scenario == 1 ? 8.0 : 2.0;

        return new DroneMobility(

                10,

                10,

                speed,

                0.0);

    }

    private static HazardModel createHazard(int scenario) {

        if (scenario == 2) {

            return new HazardModel(

                    0,

                    20,

                    1.5,

                    0.0,

                    9.0,

                    0.08);

        }

        return new HazardModel(

                200,

                200,

                0.2,

                0.0,

                2.0,

                0.08);

    }

    private static void configureScenario(

            List<FogNodeCreator.FogNode> nodes,

            int scenario) {

        if (scenario == 3) {

            for (FogNodeCreator.FogNode node : nodes) {

                if ("F1".equals(node.getName())) {

                    node.setFailureProbability(0.85);

                }

            }

        }

        if (scenario == 4) {

            for (FogNodeCreator.FogNode node : nodes) {

                if ("F1".equals(node.getName())) {

                    node.setBandwidth(100.0);

                }

            }

        }

    }

    // =================================================

    // NODE SELECTION

    // =================================================

    private static FogNodeCreator.FogNode findPrimary(

            List<FogNodeCreator.FogNode> nodes) {

        for (FogNodeCreator.FogNode node : nodes) {

            if (node != null && node.isServiceHosted()) {

                return node;

            }

        }

        return nodes.isEmpty() ? null : nodes.get(0);

    }

    private static boolean hasReplica(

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

    private static FogNodeCreator.FogNode findReplica(

            List<FogNodeCreator.FogNode> nodes,

            FogNodeCreator.FogNode primary) {

        for (FogNodeCreator.FogNode node : nodes) {

            if (node != null

                    && node != primary

                    && node.isAvailable()

                    && node.isReplicaHosted()) {

                return node;

            }

        }

        return null;

    }

    private static void promoteReplica(

            FogNodeCreator.FogNode oldPrimary,

            FogNodeCreator.FogNode newPrimary) {

        if (oldPrimary != null) {

            oldPrimary.setServiceHosted(false);

            oldPrimary.setReplicaHosted(false);

        }

        newPrimary.setReplicaHosted(false);

        newPrimary.setServiceHosted(true);

    }

    private static FogNodeCreator.FogNode findBestTarget(

            List<FogNodeCreator.FogNode> nodes,

            FogNodeCreator.FogNode current,

            HazardModel hazard,

            Task task) {

        FogNodeCreator.FogNode best = null;

        double bestLatency = Double.POSITIVE_INFINITY;

        for (FogNodeCreator.FogNode node : nodes) {

            if (node == null

                    || node == current

                    || !node.isAvailable()) {

                continue;

            }

            if (node.getAvailableCPU() < REQUIRED_CPU

                    || node.getAvailableRAM() < REQUIRED_RAM

                    || node.getBandwidth() < REQUIRED_BANDWIDTH

                    || hazard.calculateTTI(node) <= 5.0) {

                continue;

            }

            double latency = calculateLatency(node, task);

            if (latency < bestLatency

                    && latency <= SLA_LATENCY) {

                bestLatency = latency;

                best = node;

            }

        }

        return best;

    }

    // =================================================

    // LATENCY AND RISK

    // =================================================

    private static double calculateLatency(

            FogNodeCreator.FogNode node,

            Task task) {

        if (node == null

                || !node.isAvailable()

                || node.getBandwidth() <= 0

                || node.getCpu() <= 0) {

            return Double.POSITIVE_INFINITY;

        }

        double networkDelay =

                node.getBandwidth() <= 200 ? 90.0 : 10.0;

        double transmissionDelay =

                task.dataSize / node.getBandwidth();

        double processingDelay =

                task.cpuLength / node.getCpu();

        double queueDelay = 5.0;

        return networkDelay

                + transmissionDelay

                + processingDelay

                + queueDelay;

    }

    private static double normalizedRisk(

            FogNodeCreator.FogNode node,

            HazardModel hazard) {

        if (node == null || !node.isAvailable()) {

            return 1.0;

        }

        double rawRisk = hazard.calculateRisk(node);

        return Math.max(

                0.0,

                Math.min(1.0, rawRisk / 10.0));

    }

    // =================================================

    // CONSOLE TRACE

    // =================================================

    private static void printHeader(

            String scenario,

            String approach,

            int seed) {

        System.out.println();

        System.out.println("================================================");

        System.out.println("SCENARIO: " + scenario);

        System.out.println("APPROACH: " + approach);

        System.out.println("SEED: " + seed);

        System.out.println("================================================");

        System.out.printf(

                "%-6s | %-12s | %-12s | %-14s | %-12s%n",

                "Time",

                "Primary Node",

                "Action",

                "Hazard Risk",

                "Latency");

        System.out.println(

                "---------------------------------------------------------------");

    }

    private static void printStep(

            int time,

            FogNodeCreator.FogNode primary,

            CascadeKMRAlgorithm.Decision decision,

            double latency,

            boolean completed,

            HazardModel hazard) {

        String nodeName =

                primary == null ? "NONE" : primary.getName();

        double risk =

                primary == null

                        ? 1.0

                        : normalizedRisk(primary, hazard);

        System.out.printf(

                "%-6d | %-12s | %-12s | %-14.8e | %-12.4f%n",

                time,

                nodeName,

                decision.action,

                risk,

                latency);

        System.out.println("Decision Reason:");

        System.out.printf(

                "- Current node risk: %.8e%n",

                decision.currentRisk);

        System.out.printf(

                "- Predicted failure risk: %.8e%n",

                decision.predictedRisk);

        System.out.printf(

                "- Neighbouring node risk: %.8e%n",

                decision.neighbouringRisk);

        System.out.printf(

                "- Cascading risk: %.8e%n",

                decision.cascadingRisk);

        System.out.printf(

                "- Mobility risk: %.8e%n",

                decision.mobilityRisk);

        System.out.println(

                "- Selected action: " + decision.action);

        System.out.println(

                "- Selected destination: "

                + (decision.target == null

                        ? "NONE"

                        : decision.target.getName()));

        System.out.printf(

                "- Estimated action overhead: %.4f%n",

                decision.estimatedOverhead);

        System.out.println("- Reason: " + decision.reason);

        System.out.println("- Task completed: " + completed);

        System.out.println();

    }

}
