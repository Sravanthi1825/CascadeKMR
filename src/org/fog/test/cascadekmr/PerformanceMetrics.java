
package org.fog.test.cascadekmr;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PerformanceMetrics {

    private int totalTasks;
    private int completedTasks;
    private int deadlineMisses;
    private int slaViolations;

    private final List<Double> attemptedLatencies =
            new ArrayList<Double>();

    private final List<Double> successfulLatencies =
            new ArrayList<Double>();

    private double totalSimulationTime;
    private double availableServiceTime;
    private double unavailableServiceTime;

    private int migrationCount;
    private int replicationCount;

    private double migrationOverhead;
    private double replicationOverhead;

    private double energyConsumption;
    private double communicationCost;

    private double totalCPUUtilization;
    private double totalRAMUtilization;
    private int resourceSamples;

    private double totalActiveHazardRisk;
    private int hazardSamples;

    private int failoverCount;
    private double totalFailoverRecoveryTime;

    private int baselineNodeFailures = -1;
    private int cascadeNodeFailures = -1;
    private int cascadingFailuresPrevented = -1;

    // ---------------------------------------------
    // TASK METRICS
    // ---------------------------------------------

    public void recordTask(
            double latency,
            double deadline,
            boolean completed) {

        totalTasks++;

        if (Double.isFinite(latency)) {
            attemptedLatencies.add(latency);
        }

        if (completed && Double.isFinite(latency)) {
            completedTasks++;
            successfulLatencies.add(latency);
        } else {
            deadlineMisses++;
        }

        if (!Double.isFinite(latency) || latency > deadline) {
            slaViolations++;
        }
    }

    public int getTotalTasks() {
        return totalTasks;
    }

    public int getCompletedTasks() {
        return completedTasks;
    }

    public int getDeadlineMisses() {
        return deadlineMisses;
    }

    public double getTaskCompletionRate() {
        if (totalTasks == 0) return 0.0;
        return completedTasks * 100.0 / totalTasks;
    }

    // ---------------------------------------------
    // LATENCY
    // ---------------------------------------------

    public double getAverageAttemptedLatency() {
        return average(attemptedLatencies);
    }

    public double getAverageSuccessfulLatency() {
        return average(successfulLatencies);
    }

    public double getP95Latency() {
        if (successfulLatencies.isEmpty()) {
            return Double.NaN;
        }

        List<Double> sorted =
                new ArrayList<Double>(successfulLatencies);

        Collections.sort(sorted);

        int index =
                (int) Math.ceil(0.95 * sorted.size()) - 1;

        index = Math.max(0, Math.min(index, sorted.size() - 1));

        return sorted.get(index);
    }

    private double average(List<Double> values) {
        if (values.isEmpty()) return Double.NaN;

        double sum = 0.0;

        for (double value : values) {
            sum += value;
        }

        return sum / values.size();
    }

    // ---------------------------------------------
    // SLA
    // ---------------------------------------------

    public void checkSLAViolation(double latency, double deadline) {
        // Counted inside recordTask() to prevent double counting.
    }

    public double getSLAViolationRate() {
        if (totalTasks == 0) return 0.0;
        return slaViolations * 100.0 / totalTasks;
    }

    public int getSLAViolationCount() {
        return slaViolations;
    }

    // ---------------------------------------------
    // AVAILABILITY
    // ---------------------------------------------

    public void recordServiceAvailability(
            double duration,
            boolean available) {

        if (!Double.isFinite(duration) || duration <= 0) {
            return;
        }

        totalSimulationTime += duration;

        if (available) {
            availableServiceTime += duration;
        } else {
            unavailableServiceTime += duration;
        }
    }

    public void recordOutage(double duration) {
        if (Double.isFinite(duration) && duration > 0) {
            unavailableServiceTime += duration;
            totalSimulationTime += duration;
        }
    }

    public double getAvailability() {
        if (totalSimulationTime <= 0) return 0.0;

        return availableServiceTime
                * 100.0 / totalSimulationTime;
    }

    public double getOutageTime() {
        return unavailableServiceTime;
    }

    public double getTotalSimulationTime() {
        return totalSimulationTime;
    }

    // ---------------------------------------------
    // MIGRATION
    // ---------------------------------------------

    public void recordMigration(double overhead) {
        migrationCount++;

        if (Double.isFinite(overhead) && overhead >= 0) {
            migrationOverhead += overhead;
        }
    }

    public int getMigrationCount() {
        return migrationCount;
    }

    public double getMigrationOverhead() {
        return migrationOverhead;
    }

    // ---------------------------------------------
    // REPLICATION
    // ---------------------------------------------

    public void recordReplication(double overhead) {
        replicationCount++;

        if (Double.isFinite(overhead) && overhead >= 0) {
            replicationOverhead += overhead;
        }
    }

    public int getReplicationCount() {
        return replicationCount;
    }

    public double getReplicationOverhead() {
        return replicationOverhead;
    }

    // ---------------------------------------------
    // ENERGY
    // ---------------------------------------------

    public void recordEnergy(double energy) {
        if (Double.isFinite(energy) && energy >= 0) {
            energyConsumption += energy;
        }
    }

    public double getEnergyConsumption() {
        return energyConsumption;
    }

    // ---------------------------------------------
    // COMMUNICATION COST
    // ---------------------------------------------

    public void recordCommunicationCost(double cost) {
        if (Double.isFinite(cost) && cost >= 0) {
            communicationCost += cost;
        }
    }

    public double getCommunicationCost() {
        return communicationCost;
    }

    // ---------------------------------------------
    // CPU AND RAM
    // ---------------------------------------------

    public void recordResourceUtilization(
            double cpu,
            double ram) {

        if (!Double.isFinite(cpu) || !Double.isFinite(ram)) {
            return;
        }

        totalCPUUtilization +=
                Math.max(0.0, Math.min(100.0, cpu));

        totalRAMUtilization +=
                Math.max(0.0, Math.min(100.0, ram));

        resourceSamples++;
    }

    public double getAverageCPUUtilization() {
        if (resourceSamples == 0) return Double.NaN;

        return totalCPUUtilization / resourceSamples;
    }

    public double getAverageRAMUtilization() {
        if (resourceSamples == 0) return Double.NaN;

        return totalRAMUtilization / resourceSamples;
    }

    // ---------------------------------------------
    // ACTIVE NODE HAZARD RISK
    // ---------------------------------------------

    public void recordActiveHazardRisk(double risk) {
        if (Double.isFinite(risk) && risk >= 0) {
            totalActiveHazardRisk += risk;
            hazardSamples++;
        }
    }

    public double getAverageActiveHazardRisk() {
        if (hazardSamples == 0) return Double.NaN;

        return totalActiveHazardRisk / hazardSamples;
    }

    // ---------------------------------------------
    // FAILOVER
    // ---------------------------------------------

    public void recordFailover(double recoveryTime) {
        if (Double.isFinite(recoveryTime) && recoveryTime >= 0) {
            failoverCount++;
            totalFailoverRecoveryTime += recoveryTime;
        }
    }

    public int getFailoverCount() {
        return failoverCount;
    }

    public double getTotalFailoverRecoveryTime() {
        return totalFailoverRecoveryTime;
    }

    public double getAverageFailoverRecoveryTime() {
        if (failoverCount == 0) return Double.NaN;

        return totalFailoverRecoveryTime / failoverCount;
    }

    // ---------------------------------------------
    // CASCADING FAILURE COMPARISON
    // ---------------------------------------------

    public void recordCascadingFailureComparison(
            int baselineFailures,
            int cascadeFailures) {

        if (baselineFailures < 0 || cascadeFailures < 0) {
            return;
        }

        baselineNodeFailures = baselineFailures;
        cascadeNodeFailures = cascadeFailures;

        cascadingFailuresPrevented =
                Math.max(0, baselineFailures - cascadeFailures);
    }

    public int getBaselineNodeFailures() {
        return baselineNodeFailures;
    }

    public int getCascadeNodeFailures() {
        return cascadeNodeFailures;
    }

    public int getCascadingFailuresPrevented() {
        return cascadingFailuresPrevented;
    }

    // ---------------------------------------------
    // DISPLAY
    // ---------------------------------------------

    public void displayMetrics() {

        System.out.println();
        System.out.println("==============================================");
        System.out.println("FINAL PERFORMANCE SUMMARY");
        System.out.println("==============================================");

        System.out.printf("Total Tasks: %d%n", totalTasks);
        System.out.printf("Completed Tasks: %d%n", completedTasks);

        System.out.printf(
                "Task Completion Rate: %.2f%%%n",
                getTaskCompletionRate());

        printValue(
                "Average Attempted Latency",
                getAverageAttemptedLatency());

        printValue(
                "Average Successful Latency",
                getAverageSuccessfulLatency());

        printValue(
                "P95 Latency",
                getP95Latency());

        System.out.printf(
                "Availability: %.2f%%%n",
                getAvailability());

        System.out.printf(
                "SLA Violation Rate: %.2f%%%n",
                getSLAViolationRate());

        System.out.printf(
                "SLA Violations: %d%n",
                slaViolations);

        System.out.printf(
                "Service Outage Time: %.4f%n",
                getOutageTime());

        System.out.printf(
                "Migration Count: %d%n",
                migrationCount);

        System.out.printf(
                "Replication Count: %d%n",
                replicationCount);

        System.out.printf(
                "Migration Overhead: %.4f%n",
                migrationOverhead);

        System.out.printf(
                "Replication Overhead: %.4f%n",
                replicationOverhead);

        System.out.printf(
                "Energy Consumption: %.4f%n",
                energyConsumption);

        System.out.printf(
                "Communication Cost: %.4f%n",
                communicationCost);

        printValue(
                "Average CPU Utilization (%)",
                getAverageCPUUtilization());

        printValue(
                "Average RAM Utilization (%)",
                getAverageRAMUtilization());

        printValue(
                "Average Active Hazard Risk",
                getAverageActiveHazardRisk());

        System.out.printf(
                "Failover Count: %d%n",
                failoverCount);

        printValue(
                "Total Failover Recovery Time",
                getTotalFailoverRecoveryTime());

        printValue(
                "Average Failover Recovery Time",
                getAverageFailoverRecoveryTime());

        if (cascadingFailuresPrevented >= 0) {
            System.out.printf(
                    "Baseline Node Failures: %d%n",
                    baselineNodeFailures);

            System.out.printf(
                    "Cascade-KMR Node Failures: %d%n",
                    cascadeNodeFailures);

            System.out.printf(
                    "Cascading Failures Prevented: %d%n",
                    cascadingFailuresPrevented);
        } else {
            System.out.println(
                    "Cascading Failures Prevented: N/A "
                    + "(failure comparison not configured)");
        }

        System.out.println("==============================================");
    }

    private void printValue(String label, double value) {
        if (Double.isFinite(value)) {
            System.out.printf("%s: %.4f%n", label, value);
        } else {
            System.out.println(label + ": N/A");
        }
    }
}
