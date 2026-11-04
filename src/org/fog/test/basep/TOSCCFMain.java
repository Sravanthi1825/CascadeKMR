
package org.fog.test.basep;

public class TOSCCFMain {

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println(" TO&SC-CF - ALGORITHM 1: TASK OFFLOADING");
        System.out.println("==========================================");

        /*
         * Configuration values.
         * Beta, tau and iteration count are not numerically
         * specified in the paper's Table II.
         */
        double beta = 0.5;
        double tau = 100.0;
        int iterations = 10000;

        // Energy coefficient from Table II.
        double energyCoefficient = 1.0E-26;

        /*
         * Five AIoT devices, as in the paper.
         *
         * These are representative test inputs within
         * the Table II ranges, not the exact individual
         * task values used by the paper's authors.
         *
         * Data size: bits
         * CPU cycles: cycles
         * CPU frequencies: Hz
         * Transmission rates: bits/second
         * Transmission powers: watts
         */

        TaskOffloadingAlgorithm.Task[] tasks = {

            new TaskOffloadingAlgorithm.Task(
                    1,
                    0.5E6 * 8,
                    0.5E9,
                    1.0E9,
                    5.0E9,
                    2.0E9,
                    15.0E9,
                    2.5E6,
                    2.5E6,
                    0.1,
                    0.1
            ),

            new TaskOffloadingAlgorithm.Task(
                    2,
                    1.0E6 * 8,
                    1.0E9,
                    1.5E9,
                    7.0E9,
                    2.0E9,
                    15.0E9,
                    2.2E6,
                    2.5E6,
                    0.1,
                    0.1
            ),

            new TaskOffloadingAlgorithm.Task(
                    3,
                    0.8E6 * 8,
                    2.0E9,
                    2.0E9,
                    10.0E9,
                    2.0E9,
                    15.0E9,
                    2.8E6,
                    2.5E6,
                    0.1,
                    0.1
            ),

            new TaskOffloadingAlgorithm.Task(
                    4,
                    1.5E6 * 8,
                    3.0E9,
                    1.0E9,
                    12.0E9,
                    2.0E9,
                    15.0E9,
                    2.5E6,
                    2.5E6,
                    0.1,
                    0.1
            ),

            new TaskOffloadingAlgorithm.Task(
                    5,
                    0.3E6 * 8,
                    0.8E9,
                    1.5E9,
                    8.0E9,
                    2.0E9,
                    15.0E9,
                    2.0E6,
                    2.5E6,
                    0.1,
                    0.1
            )
        };

        TaskOffloadingAlgorithm algorithm =
                new TaskOffloadingAlgorithm(
                        tasks,
                        beta,
                        tau,
                        iterations,
                        energyCoefficient
                );

        System.out.println("\nStarting Algorithm 1...");

        TaskOffloadingAlgorithm.AllocationStrategy result =
                algorithm.executeAlgorithm1();

        algorithm.displayResults();

        System.out.println("\nAlgorithm 1 execution completed.");
        System.out.println("Selected allocation: " + result);
    }
}
