
package org.fog.test.basepaper;

import org.fog.test.basepaper.algorithm1.TaskOffloadingAlgorithm.Decision;
import org.fog.test.basepaper.algorithm3.TOSCCFAlgorithm;
import org.fog.test.basepaper.model.Task;
import org.fog.test.basepaper.model.Service;

public class TOSCCFMain {

    public static void main(String[] args) {

        System.out.println("==============================================");
        System.out.println(" TO&SC-CF: CLOUD-ASSISTED FOG COMPUTING");
        System.out.println("==============================================");

        // Simulation parameters
        double beta = 0.5;
        double tau = 100.0;
        int iterations = 10000;
        double omega = 1.0E-26;

        int maximumFogStorage = 8;

        /*
         * Five AIoT devices.
         * Individual values are illustrative inputs,
         * not exact values reported for each device.
         */

        Task[] tasks = {

            new Task(
                    1, 0.5E6 * 8, 0.5E9,
                    1.0E9, 2.0E9,
                    5.0E9, 15.0E9,
                    2.5E6, 2.5E6,
                    0.1, 0.1, 1),

            new Task(
                    2, 1.0E6 * 8, 1.0E9,
                    1.5E9, 2.0E9,
                    7.0E9, 15.0E9,
                    2.2E6, 2.5E6,
                    0.1, 0.1, 2),

            new Task(
                    3, 0.8E6 * 8, 2.0E9,
                    2.0E9, 2.0E9,
                    10.0E9, 15.0E9,
                    2.8E6, 2.5E6,
                    0.1, 0.1, 1),

            new Task(
                    4, 1.5E6 * 8, 3.0E9,
                    1.0E9, 2.0E9,
                    12.0E9, 15.0E9,
                    2.5E6, 2.5E6,
                    0.1, 0.1, 3),

            new Task(
                    5, 0.3E6 * 8, 0.8E9,
                    1.5E9, 2.0E9,
                    8.0E9, 15.0E9,
                    2.0E6, 2.5E6,
                    0.1, 0.1, 2)
        };

        /*
         * Three computation services.
         *
         * 1 = requested by the device
         * 0 = not requested
         *
         * Storage and request mappings are illustrative.
         */

        Service[] services = {

            new Service(
                    1,
                    4,
                    new int[] {1, 0, 1, 0, 0}),

            new Service(
                    2,
                    3,
                    new int[] {0, 1, 0, 0, 1}),

            new Service(
                    3,
                    5,
                    new int[] {0, 0, 0, 1, 0})
        };

        System.out.println("\nNumber of AIoT devices: "
                + tasks.length);

        System.out.println("Number of services: "
                + services.length);

        System.out.println("Fog storage capacity: "
                + maximumFogStorage);

        /*
         * Create the combined TO&SC-CF algorithm.
         */

        TOSCCFAlgorithm algorithm =
                new TOSCCFAlgorithm(
                        tasks,
                        services,
                        beta,
                        tau,
                        iterations,
                        omega,
                        maximumFogStorage);

        /*
         * Execute Algorithms 1, 2 and 3.
         */

        System.out.println("\nStarting TO&SC-CF simulation...");

        Decision[] finalAllocation =
                algorithm.executeAlgorithm3();

        /*
         * Display final results.
         */

        algorithm.displayFinalResults();

        System.out.println("\n========== FINAL TASK ALLOCATION ==========");

        for (int i = 0; i < tasks.length; i++) {

            System.out.println(
                    "Task " + tasks[i].getTaskId()
                    + " -> " + finalAllocation[i]);
        }

        System.out.println(
                "\nFinal weighted system cost: "
                + algorithm.getTotalFinalCost());

        System.out.println("\nSimulation completed.");

        System.out.println("==============================================");
    }
}
