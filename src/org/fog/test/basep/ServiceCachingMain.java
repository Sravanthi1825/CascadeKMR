
package org.fog.test.basep;

public class ServiceCachingMain {

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println(" TO&SC-CF - ALGORITHM 2: SERVICE CACHING");
        System.out.println("==========================================");

        /*
         * Five AIoT devices and three computation services.
         *
         * Each request array represents lambda_n^k:
         * 1 = task requests the service
         * 0 = task does not request the service
         *
         * These are illustrative test inputs.
         * The paper specifies five devices and three services,
         * but does not provide these exact individual request
         * mappings or individual service storage sizes.
         */

        ServiceCachingAlgorithm.Service[] services = {

            new ServiceCachingAlgorithm.Service(
                    1,
                    4,
                    new int[] {1, 1, 1, 0, 0}
            ),

            new ServiceCachingAlgorithm.Service(
                    2,
                    3,
                    new int[] {0, 1, 1, 1, 0}
            ),

            new ServiceCachingAlgorithm.Service(
                    3,
                    5,
                    new int[] {1, 0, 0, 1, 1}
            )
        };

        /*
         * Illustrative fog storage capacity.
         * The exact numerical capacity must be supplied
         * from the experiment configuration.
         */
        int fogStorageCapacity = 8;

        ServiceCachingAlgorithm algorithm =
                new ServiceCachingAlgorithm(
                        services,
                        fogStorageCapacity
                );

        System.out.println("\nRunning Algorithm 2...");

        boolean[] result = algorithm.executeAlgorithm2();

        algorithm.displayResults();

        System.out.println("\nAlgorithm 2 completed.");

        for (int i = 0; i < result.length; i++) {

            System.out.println(
                    "Service " + services[i].serviceId
                    + " cached = " + result[i]);
        }
    }
}
