
package org.fog.test.stem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.fog.test.stem.placement.GreedyEdgePlacement;
import org.fog.test.stem.placement.GreedyEdgePlacement.FogNode;
import org.fog.test.stem.placement.GreedyEdgePlacement.Task;
import org.fog.test.stem.placement.GreedyEdgePlacement.PlacementResult;
import org.fog.test.stem.scheduling.AdaptiveScheduler;
import org.fog.test.stem.scheduling.AdaptiveScheduler.STEMTask;

public class STEMOrchestration {

    private final GreedyEdgePlacement placement;
    private final AdaptiveScheduler scheduler;

    private final List<FogNode> nodes;

    private final Map<String, String> previousPlacements;
    private final Map<String, String> replicas;

    public STEMOrchestration() {

        placement = new GreedyEdgePlacement();
        scheduler = new AdaptiveScheduler();

        previousPlacements = new HashMap<>();
        replicas = new HashMap<>();

        nodes = createNodes();
    }

    // Create decision-model nodes matching the FogTopology capacities.
    private List<FogNode> createNodes() {

        List<FogNode> result = new ArrayList<>();

        result.add(new FogNode(
                "fog-1",
                2000, 2048,
                10000, 2,
                87.53, 82.44,
                0.95, false));

        result.add(new FogNode(
                "fog-2",
                2000, 2048,
                10000, 2,
                87.53, 82.44,
                0.95, false));

        result.add(new FogNode(
                "fog-3",
                2000, 2048,
                10000, 2,
                87.53, 82.44,
                0.95, false));

        result.add(new FogNode(
                "cloud",
                44800, 40000,
                10000, 100,
                1648, 1332,
                0.99, true));

        return result;
    }

    // Execute one complete orchestration batch.
    public void executeBatch(
            int batchId,
            double[] securityRisks) {

        if (securityRisks == null || securityRisks.length == 0) {
            throw new IllegalArgumentException(
                    "Security risks are required.");
        }

        System.out.println("\n======================================");
        System.out.println("STEM ORCHESTRATION - BATCH " + batchId);
        System.out.println("======================================");

        // Restore resources for this independent decision batch.
        resetNodeResources();

        List<Task> placementTasks = new ArrayList<>();

        // Step 1: Create tasks and calculate their classification priority.
        for (int i = 0; i < securityRisks.length; i++) {

            double risk = clamp(securityRisks[i]);

            int priority;

            if (risk >= 0.75) {
                priority = 3;
            } else if (risk >= 0.40) {
                priority = 2;
            } else {
                priority = 1;
            }

            String taskId = "SENSOR-TASK-" + (i + 1);

            double utilization = 0.25 + risk * 0.5;

            STEMTask schedulingTask = new STEMTask(
                    taskId,
                    priority,
                    utilization,
                    risk);

            scheduler.addTask(schedulingTask);

            Task placementTask = new Task(
                    taskId,
                    300 + (priority * 100),
                    256,
                    0.5,
                    1000,
                    0.70,
                    risk);

            placementTasks.add(placementTask);
        }

        // Step 2: Adaptive scheduling.
        List<STEMTask> rankedTasks = scheduler.scheduleTasks();

        System.out.println("\n========== TASK RANKING ==========");

        scheduler.printSchedule(rankedTasks);

        // Step 3: Greedy edge placement.
        System.out.println("\n========== FOG PLACEMENT ==========");

        for (STEMTask ranked : rankedTasks) {

            Task task = findTask(
                    placementTasks,
                    ranked.taskId);

            PlacementResult result =
                    placement.placeTask(task, nodes);

            System.out.println(
                    "\nTask: " + result.taskId
                    + "\nSelected Node: " + result.selectedNode
                    + "\nStatus: " + result.status
                    + "\nLatency: "
                    + String.format("%.3f", result.latencyMs)
                    + " ms"
                    + "\nEnergy: "
                    + String.format("%.4f", result.energyJoules)
                    + " J"
                    + "\nPlacement Cost: "
                    + String.format("%.4f", result.totalCost));

            // Step 4: Track migration decisions.
            if (result.selectedNode != null
                    && !"NONE".equals(result.selectedNode)) {

                recordMigration(
                        result.taskId,
                        result.selectedNode);
            }

            // Step 5: Replication decision for critical tasks.
            if (ranked.classPriority == 3
                    && result.selectedNode != null
                    && !"NONE".equals(result.selectedNode)
                    && !"cloud".equals(result.selectedNode)) {

                replicateTask(
                        result.taskId,
                        result.selectedNode);
            }
        }

        System.out.println("\n========== BATCH COMPLETE ==========");
    }

    // Record a change in the selected placement.
    private void recordMigration(
            String taskId,
            String newNode) {

        String oldNode = previousPlacements.get(taskId);

        if (oldNode != null && !oldNode.equals(newNode)) {

            System.out.println(
                    "[MIGRATION DECISION] "
                    + taskId
                    + " : " + oldNode
                    + " -> " + newNode);
        }

        previousPlacements.put(taskId, newNode);
    }

    // Find another feasible fog node for a critical task replica.
    private void replicateTask(
            String taskId,
            String primaryNode) {

        for (FogNode node : nodes) {

            if (!node.cloudNode
                    && !node.name.equals(primaryNode)
                    && node.availableMips >= 300
                    && node.availableMemory >= 256) {

                node.availableMips -= 300;
                node.availableMemory -= 256;

                replicas.put(taskId, node.name);

                System.out.println(
                        "[REPLICATION DECISION] "
                        + taskId
                        + " | Primary: " + primaryNode
                        + " | Replica: " + node.name);

                return;
            }
        }

        System.out.println(
                "[REPLICATION UNAVAILABLE] " + taskId);
    }

    // Find the placement task by its ID.
    private Task findTask(
            List<Task> tasks,
            String taskId) {

        for (Task task : tasks) {

            if (task.taskId.equals(taskId)) {
                return task;
            }
        }

        throw new IllegalStateException(
                "Task not found: " + taskId);
    }

    // Reset modeled resources before the next independent batch.
    private void resetNodeResources() {

        for (FogNode node : nodes) {

            node.availableMips = node.totalMips;
            node.availableMemory = node.totalMemory;
        }
    }

    private double clamp(double value) {

        return Math.max(0.0, Math.min(1.0, value));
    }

    // Display recorded placement history.
    public void printPlacementHistory() {

        System.out.println("\n========== PLACEMENT HISTORY ==========");

        for (Map.Entry<String, String> entry
                : previousPlacements.entrySet()) {

            System.out.println(
                    entry.getKey() + " -> " + entry.getValue());
        }

        System.out.println("\n========== REPLICA HISTORY ==========");

        for (Map.Entry<String, String> entry
                : replicas.entrySet()) {

            System.out.println(
                    entry.getKey() + " -> " + entry.getValue());
        }
    }
}
