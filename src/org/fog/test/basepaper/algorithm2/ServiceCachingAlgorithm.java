
package org.fog.test.basepaper.algorithm2;

import org.fog.test.basepaper.model.Service;

public class ServiceCachingAlgorithm {

    private final Service[] services;
    private final int maximumFogStorage;

    private int[][] dp;
    private boolean[] cachingDecisions;

    private int usedStorage;
    private int remainingStorage;
    private int totalPopularity;

    private boolean executed;

    public ServiceCachingAlgorithm(
            Service[] services,
            int maximumFogStorage) {

        if (services == null || services.length == 0) {
            throw new IllegalArgumentException(
                    "Service list cannot be empty.");
        }

        if (maximumFogStorage < 0) {
            throw new IllegalArgumentException(
                    "Fog storage cannot be negative.");
        }

        this.services = services.clone();
        this.maximumFogStorage = maximumFogStorage;

        this.cachingDecisions =
                new boolean[services.length];

        this.executed = false;

        validateStorageValues();
    }

    /*
     * The DP capacity uses integer storage units,
     * as required by the O((S+1)(K+1)) formulation.
     */
    private void validateStorageValues() {

        for (Service service : services) {

            double size = service.getStorageSize();

            if (size != Math.rint(size)) {
                throw new IllegalArgumentException(
                        "Service storage must use integer units "
                        + "for this DP implementation.");
            }
        }
    }

    /*
     * 0-1 Knapsack-Based Dynamic Service Caching.
     *
     * L_k = service popularity
     * s_k = service storage requirement
     * S   = maximum fog storage
     *
     * dp[k][s] = maximum popularity obtainable
     * using the first k services and capacity s.
     */
    public boolean[] executeAlgorithm2() {

        int K = services.length;
        int S = maximumFogStorage;

        dp = new int[K + 1][S + 1];

        // Dynamic programming.
        for (int k = 1; k <= K; k++) {

            int serviceStorage =
                    (int) services[k - 1].getStorageSize();

            int popularity =
                    services[k - 1].getPopularity();

            for (int s = 0; s <= S; s++) {

                // Service cannot fit.
                if (serviceStorage > s) {

                    dp[k][s] = dp[k - 1][s];

                } else {

                    // Do not cache the service.
                    int exclude =
                            dp[k - 1][s];

                    // Cache the service.
                    int include =
                            popularity
                            + dp[k - 1][s - serviceStorage];

                    dp[k][s] = Math.max(
                            exclude, include);
                }
            }
        }

        // Recover optimal binary caching decisions.
        for (int k = K; k >= 1; k--) {

            if (dp[k][S] != dp[k - 1][S]) {

                cachingDecisions[k - 1] = true;

                S -= (int) services[k - 1].getStorageSize();
            }
        }

        // Update service caching indicators.
        for (int k = 0; k < K; k++) {

            services[k].setCached(
                    cachingDecisions[k] ? 1 : 0);
        }

        calculateFinalStorage();

        executed = true;

        return cachingDecisions.clone();
    }

    private void calculateFinalStorage() {

        usedStorage = 0;
        totalPopularity = 0;

        for (int k = 0; k < services.length; k++) {

            if (cachingDecisions[k]) {

                usedStorage +=
                        (int) services[k].getStorageSize();

                totalPopularity +=
                        services[k].getPopularity();
            }
        }

        remainingStorage =
                maximumFogStorage - usedStorage;
    }

    public boolean isServiceCached(int serviceId) {

        checkExecution();

        for (Service service : services) {

            if (service.getServiceId() == serviceId) {
                return service.isCached();
            }
        }

        throw new IllegalArgumentException(
                "Service not found: " + serviceId);
    }

    public boolean[] getCachingDecisions() {

        checkExecution();

        return cachingDecisions.clone();
    }

    public int getUsedStorage() {
        checkExecution();
        return usedStorage;
    }

    public int getRemainingStorage() {
        checkExecution();
        return remainingStorage;
    }

    public int getTotalPopularity() {
        checkExecution();
        return totalPopularity;
    }

    private void checkExecution() {

        if (!executed) {
            throw new IllegalStateException(
                    "Execute Algorithm 2 first.");
        }
    }

    public void displayResults() {

        checkExecution();

        System.out.println(
                "\n========== ALGORITHM 2 RESULTS ==========");

        System.out.println(
                "Maximum fog storage: " + maximumFogStorage);

        System.out.println("\nService caching decisions:");

        for (int k = 0; k < services.length; k++) {

            Service service = services[k];

            System.out.println(
                    "Service " + service.getServiceId()
                    + " | Storage = " + service.getStorageSize()
                    + " | Popularity = " + service.getPopularity()
                    + " | Cached = "
                    + (cachingDecisions[k] ? 1 : 0));
        }

        System.out.println("\nUsed storage: " + usedStorage);

        System.out.println(
                "Remaining storage: " + remainingStorage);

        System.out.println(
                "Total cached popularity: " + totalPopularity);

        System.out.println(
                "==========================================");
    }
}
