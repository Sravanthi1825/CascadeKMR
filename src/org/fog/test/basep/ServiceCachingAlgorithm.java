
package org.fog.test.basep;

import java.util.Arrays;

public class ServiceCachingAlgorithm {

    /*
     * One computation service.
     *
     * serviceId: service identifier
     * storageSize: storage required by this service
     * requests: lambda_n^k for each AIoT task
     */
    public static class Service {

        public int serviceId;
        public int storageSize;
        public int[] requests;

        public int popularity;

        public Service(
                int serviceId,
                int storageSize,
                int[] requests) {

            if (storageSize <= 0) {
                throw new IllegalArgumentException(
                        "Service storage must be positive.");
            }

            if (requests == null || requests.length == 0) {
                throw new IllegalArgumentException(
                        "Service request information is required.");
            }

            this.serviceId = serviceId;
            this.storageSize = storageSize;
            this.requests = requests.clone();

            calculatePopularity();
        }

        /*
         * Equation (19):
         *
         * L_k = sum(lambda_n^k), n belongs to N
         *
         * lambda_n^k = 1 if task n requests service k.
         * lambda_n^k = 0 otherwise.
         */
        private void calculatePopularity() {

            popularity = 0;

            for (int request : requests) {

                if (request != 0 && request != 1) {
                    throw new IllegalArgumentException(
                            "Each service request indicator must be 0 or 1.");
                }

                popularity += request;
            }
        }
    }

    private final Service[] services;
    private final int fogStorageCapacity;

    private int[][] dp;

    private boolean[] cacheDecisions;

    private int totalCachedStorage;
    private int totalCachedPopularity;

    private boolean executed = false;

    /*
     * Constructor
     *
     * services: all requested computation services
     * fogStorageCapacity: maximum fog storage
     */
    public ServiceCachingAlgorithm(
            Service[] services,
            int fogStorageCapacity) {

        if (services == null || services.length == 0) {
            throw new IllegalArgumentException(
                    "At least one service is required.");
        }

        if (fogStorageCapacity < 0) {
            throw new IllegalArgumentException(
                    "Fog storage capacity cannot be negative.");
        }

        this.services = services.clone();
        this.fogStorageCapacity = fogStorageCapacity;

        validateServices();

        dp = new int[
                services.length + 1
        ][
                fogStorageCapacity + 1
        ];

        cacheDecisions = new boolean[services.length];
    }

    /*
     * Validate unique service identifiers and common
     * request-vector length.
     */
    private void validateServices() {

        int numberOfTasks = services[0].requests.length;

        for (int i = 0; i < services.length; i++) {

            if (services[i].requests.length != numberOfTasks) {
                throw new IllegalArgumentException(
                        "All services must have the same number of tasks.");
            }

            for (int j = i + 1; j < services.length; j++) {

                if (services[i].serviceId == services[j].serviceId) {
                    throw new IllegalArgumentException(
                            "Duplicate service ID: "
                                    + services[i].serviceId);
                }
            }
        }
    }

    /*
     * Algorithm 2: 0-1 Knapsack-Based Dynamic Service Caching.
     *
     * Objective:
     * Maximize sum(L_k * cacheDecision_k)
     *
     * Subject to:
     * sum(s_k * cacheDecision_k) <= fogStorageCapacity
     *
     * cacheDecision_k belongs to {0,1}.
     */
    public boolean[] executeAlgorithm2() {

        int numberOfServices = services.length;

        /*
         * Step 1:
         * Initialize the dynamic programming table.
         *
         * dp[i][w] represents the maximum popularity
         * achievable using the first i services
         * with storage capacity w.
         */

        for (int i = 0; i <= numberOfServices; i++) {
            dp[i][0] = 0;
        }

        for (int w = 0; w <= fogStorageCapacity; w++) {
            dp[0][w] = 0;
        }

        /*
         * Step 2:
         * Process each service.
         */
        for (int i = 1; i <= numberOfServices; i++) {

            Service service = services[i - 1];

            int storage = service.storageSize;
            int popularity = service.popularity;

            for (int w = 0; w <= fogStorageCapacity; w++) {

                /*
                 * If service storage exceeds available
                 * capacity, it cannot be cached.
                 */
                if (storage > w) {

                    dp[i][w] = dp[i - 1][w];

                } else {

                    /*
                     * Option 1: Do not cache this service.
                     */
                    int notCached = dp[i - 1][w];

                    /*
                     * Option 2: Cache this service.
                     */
                    int cached =
                            popularity
                            + dp[i - 1][w - storage];

                    /*
                     * Choose the option producing
                     * maximum total popularity.
                     */
                    dp[i][w] = Math.max(
                            notCached, cached);
                }
            }
        }

        /*
         * Step 3:
         * Backtrack through the DP table to obtain
         * the optimal binary caching decisions.
         */
        Arrays.fill(cacheDecisions, false);

        int remainingStorage = fogStorageCapacity;

        for (int i = numberOfServices; i >= 1; i--) {

            /*
             * If the value differs from the previous row,
             * the service was included in the optimal solution.
             */
            if (dp[i][remainingStorage]
                    != dp[i - 1][remainingStorage]) {

                cacheDecisions[i - 1] = true;

                remainingStorage -=
                        services[i - 1].storageSize;
            }
        }

        /*
         * Step 4:
         * Calculate final storage and popularity.
         */
        calculateFinalResults();

        executed = true;

        return cacheDecisions.clone();
    }

    /*
     * Calculate the total storage and popularity
     * of the selected cached services.
     */
    private void calculateFinalResults() {

        totalCachedStorage = 0;
        totalCachedPopularity = 0;

        for (int i = 0; i < services.length; i++) {

            if (cacheDecisions[i]) {

                totalCachedStorage +=
                        services[i].storageSize;

                totalCachedPopularity +=
                        services[i].popularity;
            }
        }
    }

    /*
     * Check whether a particular service is cached.
     */
    public boolean isServiceCached(int serviceId) {

        if (!executed) {
            throw new IllegalStateException(
                    "Execute Algorithm 2 first.");
        }

        for (int i = 0; i < services.length; i++) {

            if (services[i].serviceId == serviceId) {
                return cacheDecisions[i];
            }
        }

        throw new IllegalArgumentException(
                "Unknown service ID: " + serviceId);
    }

    /*
     * Display service popularity and caching decisions.
     */
    public void displayResults() {

        if (!executed) {
            throw new IllegalStateException(
                    "Execute Algorithm 2 first.");
        }

        System.out.println(
                "\n========== ALGORITHM 2 RESULTS ==========");

        System.out.println(
                "Number of services: " + services.length);

        System.out.println(
                "Maximum fog storage: " + fogStorageCapacity);

        System.out.println(
                "\n---------- SERVICE POPULARITY ----------");

        for (Service service : services) {

            System.out.println(
                    "Service " + service.serviceId
                    + " | Popularity = " + service.popularity
                    + " | Storage = " + service.storageSize);
        }

        System.out.println(
                "\n---------- CACHING DECISIONS ----------");

        for (int i = 0; i < services.length; i++) {

            System.out.println(
                    "Service " + services[i].serviceId
                    + " -> "
                    + (cacheDecisions[i]
                            ? "CACHED"
                            : "NOT CACHED"));
        }

        System.out.println(
                "\n---------- FINAL STORAGE ----------");

        System.out.println(
                "Used storage: " + totalCachedStorage);

        System.out.println(
                "Available storage: "
                + (fogStorageCapacity - totalCachedStorage));

        System.out.println(
                "Maximum storage: " + fogStorageCapacity);

        System.out.println(
                "Total cached popularity: "
                + totalCachedPopularity);

        System.out.println(
                "\n==========================================");
    }

    public boolean[] getCacheDecisions() {

        if (!executed) {
            throw new IllegalStateException(
                    "Execute Algorithm 2 first.");
        }

        return cacheDecisions.clone();
    }

    public int getTotalCachedStorage() {
        return totalCachedStorage;
    }

    public int getTotalCachedPopularity() {
        return totalCachedPopularity;
    }

    public int getFogStorageCapacity() {
        return fogStorageCapacity;
    }

    public int getRemainingStorage() {
        return fogStorageCapacity - totalCachedStorage;
    }

    public int[][] getDPTable() {
        return dp;
    }
}
