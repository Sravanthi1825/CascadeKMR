
package org.fog.test.stem.scheduling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class AdaptiveScheduler {

    public static class STEMTask {

        public String taskId;

        // 1 = Normal, 2 = Suspicious, 3 = Critical
        public int classPriority;

        public double resourceUtilization;
        public double securityRisk;

        public double priorityScore;

        public STEMTask(
                String taskId,
                int classPriority,
                double resourceUtilization,
                double securityRisk) {

            this.taskId = taskId;
            this.classPriority = classPriority;
            this.resourceUtilization = resourceUtilization;
            this.securityRisk = securityRisk;
        }
    }

    private static final double W_PRIORITY = 0.50;
    private static final double W_RESOURCE = 0.30;
    private static final double W_SECURITY = 0.20;

    private final List<STEMTask> pendingTasks;

    public AdaptiveScheduler() {
        pendingTasks = new ArrayList<>();
    }

    // Add a task to the scheduling queue
    public void addTask(STEMTask task) {

        if (task == null) {
            throw new IllegalArgumentException(
                    "Task cannot be null.");
        }

        pendingTasks.add(task);
    }

    // Calculate task priority score
    private double calculatePriority(STEMTask task) {

        double normalizedPriority =
                task.classPriority / 3.0;

        double normalizedResource =
                clamp(task.resourceUtilization);

        double normalizedSecurity =
                clamp(task.securityRisk);

        return W_PRIORITY * normalizedPriority
                + W_RESOURCE * normalizedResource
                + W_SECURITY * normalizedSecurity;
    }

    // Schedule tasks in descending priority order
    public List<STEMTask> scheduleTasks() {

        for (STEMTask task : pendingTasks) {

            task.priorityScore =
                    calculatePriority(task);
        }

        Collections.sort(
                pendingTasks,
                new Comparator<STEMTask>() {

                    @Override
                    public int compare(
                            STEMTask first,
                            STEMTask second) {

                        return Double.compare(
                                second.priorityScore,
                                first.priorityScore);
                    }
                });

        List<STEMTask> scheduledTasks =
                new ArrayList<>(pendingTasks);

        pendingTasks.clear();

        return scheduledTasks;
    }

    // Display the scheduling order
    public void printSchedule(List<STEMTask> tasks) {

        System.out.println("----------------------------------");
        System.out.println("STEM ADAPTIVE SCHEDULING ORDER");
        System.out.println("----------------------------------");

        for (int i = 0; i < tasks.size(); i++) {

            STEMTask task = tasks.get(i);

            System.out.println(
                    (i + 1) + ". Task: " + task.taskId
                    + " | Class Priority: " + task.classPriority
                    + " | Score: "
                    + String.format("%.4f", task.priorityScore));
        }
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
