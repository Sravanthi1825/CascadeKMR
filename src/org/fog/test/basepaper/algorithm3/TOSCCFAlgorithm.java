
package org.fog.test.basepaper.algorithm3;

import java.util.Arrays;

import org.fog.test.basepaper.algorithm1.TaskOffloadingAlgorithm;
import org.fog.test.basepaper.algorithm1.TaskOffloadingAlgorithm.Decision;
import org.fog.test.basepaper.algorithm2.ServiceCachingAlgorithm;
import org.fog.test.basepaper.model.Task;
import org.fog.test.basepaper.model.Service;

public class TOSCCFAlgorithm {

    private final Task[] tasks;
    private final Service[] services;

    private final double beta;
    private final double tau;
    private final int iterations;
    private final double omega;

    private final int maximumFogStorage;

    private Decision[] algorithm1Allocation;
    private Decision[] finalAllocation;

    private TaskOffloadingAlgorithm offloadingAlgorithm;
    private ServiceCachingAlgorithm cachingAlgorithm;

    private double totalFinalCost;

    public TOSCCFAlgorithm(
            Task[] tasks,
            Service[] services,
            double beta,
            double tau,
            int iterations,
            double omega,
            int maximumFogStorage) {

        if (tasks == null || tasks.length == 0) {
            throw new IllegalArgumentException(
                    "Tasks cannot be empty.");
        }

        if (services == null || services.length == 0) {
            throw new IllegalArgumentException(
                    "Services cannot be empty.");
        }

        this.tasks = tasks.clone();
        this.services = services.clone();

        this.beta = beta;
        this.tau = tau;
        this.iterations = iterations;
        this.omega = omega;
        this.maximumFogStorage = maximumFogStorage;
    }

    /*
     * Local delay:
     * Equation (1): T_n^l = c_n / f_n
     */
    private double calculateLocalDelay(Task task) {

        return task.getCpuCycles()
                / task.getLocalFrequency();
    }

    /*
     * Local energy:
     * Equation (2): E_n^l = omega * c_n * (f_n)^2
     */
    private double calculateLocalEnergy(Task task) {

        return omega
                * task.getCpuCycles()
                * Math.pow(task.getLocalFrequency(), 2);
    }

    /*
     * Cloud transmission delay:
     * Equation (6): T_trans^(c,n) = b_n / r_n^c
     */
    private double calculateCloudDelay(Task task) {

        return task.getDataBits()
                / task.getCloudRate();
    }

    /*
     * Cloud transmission energy:
     * Equation (7): E_trans^(c,n) = p_n^c * T_trans^(c,n)
     */
    private double calculateCloudEnergy(Task task) {

        return task.getCloudPower()
                * calculateCloudDelay(task);
    }

    /*
     * Weighted local processing cost:
     * f_local = beta*T_local + (1-beta)*E_local
     */
    private double calculateLocalCost(Task task) {

        double delay = calculateLocalDelay(task);
        double energy = calculateLocalEnergy(task);

        return beta * delay
                + (1.0 - beta) * energy;
    }

    /*
     * Weighted cloud processing cost:
     * f_cloud = beta*T_cloud + (1-beta)*E_cloud
     */
    private double calculateCloudCost(Task task) {

        double delay = calculateCloudDelay(task);
        double energy = calculateCloudEnergy(task);

        return beta * delay
                + (1.0 - beta) * energy;
    }

    /*
     * Check whether the requested service exists.
     */
    private boolean isServiceAvailable(int serviceId) {

        for (Service service : services) {

            if (service.getServiceId() == serviceId) {
                return service.isCached();
            }
        }

        throw new IllegalArgumentException(
                "Requested service " + serviceId
                + " is not present in the service list.");
    }

    /*
     * Algorithm 3:
     *
     * Step 1: Execute Algorithm 1.
     * Step 2: Execute Algorithm 2.
     * Step 3: Adjust the offloading decisions according
     *         to service caching availability.
     */
    public Decision[] executeAlgorithm3() {

        System.out.println(
                "\n==========================================");

        System.out.println(
                " ALGORITHM 3: TO&SC-CF");

        System.out.println(
                "==========================================");

        /*
         * Step 1:
         * Task offloading based on Algorithm 1.
         */
        System.out.println(
                "\nStep 1: Executing Algorithm 1...");

        offloadingAlgorithm =
                new TaskOffloadingAlgorithm(
                        tasks,
                        beta,
                        tau,
                        iterations,
                        omega);

        algorithm1Allocation =
                offloadingAlgorithm.executeAlgorithm1();

        offloadingAlgorithm.displayResults();

        /*
         * Step 2:
         * Service caching based on Algorithm 2.
         */
        System.out.println(
                "\nStep 2: Executing Algorithm 2...");

        cachingAlgorithm =
                new ServiceCachingAlgorithm(
                        services,
                        maximumFogStorage);

        cachingAlgorithm.executeAlgorithm2();

        cachingAlgorithm.displayResults();

        /*
         * Step 3:
         * Adjust decisions according to caching.
         */
        System.out.println(
                "\nStep 3: Adjusting task allocations...");

        finalAllocation = algorithm1Allocation.clone();

        for (int n = 0; n < tasks.length; n++) {

            Task task = tasks[n];

            /*
             * Only tasks initially assigned to fog
             * need the service availability check.
             */
            if (algorithm1Allocation[n] == Decision.FOG) {

                int serviceId = task.getServiceId();

                boolean cached =
                        isServiceAvailable(serviceId);

                task.setFogServiceCached(cached);

                /*
                 * If service is cached:
                 * retain fog offloading.
                 */
                if (cached) {

                    finalAllocation[n] = Decision.FOG;

                } else {

                    /*
                     * If service is not cached:
                     * compare local and cloud costs.
                     */
                    double localCost =
                            calculateLocalCost(task);

                    double cloudCost =
                            calculateCloudCost(task);

                    if (localCost <= cloudCost) {

                        finalAllocation[n] = Decision.LOCAL;

                    } else {

                        finalAllocation[n] = Decision.CLOUD;
                    }
                }

            } else {

                task.setFogServiceCached(false);
                finalAllocation[n] = Decision.LOCAL;
            }
        }

        /*
         * Store final binary allocation indicators.
         *
         * x_n^l, x_n^f, x_n^c belong to {0,1}.
         */
        updateTaskAllocations();

        calculateFinalSystemCost();

        return finalAllocation.clone();
    }

    /*
     * Update the allocation variables in Task.java.
     */
    private void updateTaskAllocations() {

        for (int n = 0; n < tasks.length; n++) {

            int local = 0;
            int fog = 0;
            int cloud = 0;

            if (finalAllocation[n] == Decision.LOCAL) {
                local = 1;
            } else if (finalAllocation[n] == Decision.FOG) {
                fog = 1;
            } else if (finalAllocation[n] == Decision.CLOUD) {
                cloud = 1;
            }

            tasks[n].setAllocation(local, fog, cloud);
        }
    }

    /*
     * Calculate the final weighted system cost.
     */
    private void calculateFinalSystemCost() {

        totalFinalCost = 0.0;

        for (int n = 0; n < tasks.length; n++) {

            Task task = tasks[n];

            if (finalAllocation[n] == Decision.LOCAL) {

                totalFinalCost += calculateLocalCost(task);

            } else if (finalAllocation[n] == Decision.CLOUD) {

                totalFinalCost += calculateCloudCost(task);

            } else {

                double fogDelay =
                        task.getDataBits() / task.getFogRate()
                        + task.getCpuCycles() / task.getFogFrequency();

                double fogEnergy =
                        task.getFogPower()
                        * (task.getDataBits() / task.getFogRate());

                totalFinalCost +=
                        beta * fogDelay
                        + (1.0 - beta) * fogEnergy;
            }
        }
    }

    /*
     * Display final results.
     */
    public void displayFinalResults() {

        if (finalAllocation == null) {
            throw new IllegalStateException(
                    "Execute Algorithm 3 first.");
        }

        System.out.println(
                "\n==========================================");

        System.out.println(
                " FINAL TO&SC-CF RESULTS");

        System.out.println(
                "==========================================");

        for (int n = 0; n < tasks.length; n++) {

            Task task = tasks[n];

            System.out.println(
                    "Task " + task.getTaskId()
                    + " | Service " + task.getServiceId()
                    + " | Cached = " + task.isFogServiceCached()
                    + " | Final allocation = "
                    + finalAllocation[n]);
        }

        System.out.println(
                "\nFinal weighted system cost = "
                + totalFinalCost);

        System.out.println(
                "Final allocation = "
                + Arrays.toString(finalAllocation));

        System.out.println(
                "==========================================");
    }

    public Decision[] getFinalAllocation() {

        return finalAllocation == null
                ? null : finalAllocation.clone();
    }

    public double getTotalFinalCost() {
        return totalFinalCost;
    }

    public boolean[] getCachingDecisions() {

        if (cachingAlgorithm == null) {
            throw new IllegalStateException(
                    "Execute Algorithm 3 first.");
        }

        return cachingAlgorithm.getCachingDecisions();
    }
}
