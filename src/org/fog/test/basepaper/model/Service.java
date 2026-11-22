
package org.fog.test.basepaper.model;

public class Service {

    // Service identifier: k
    private final int serviceId;

    // Storage requirement: s_k
    private final double storageSize;

    // Request indicator: lambda_n^k
    // 1 = task requests service
    // 0 = task does not request service
    private final int[] requestIndicators;

    // Service popularity: L_k
    private int popularity;

    // Binary caching decision: b_k
    // 1 = cached
    // 0 = not cached
    private int cached;

    public Service(
            int serviceId,
            double storageSize,
            int[] requestIndicators) {

        if (serviceId <= 0) {
            throw new IllegalArgumentException(
                    "Service ID must be positive.");
        }

        if (storageSize <= 0) {
            throw new IllegalArgumentException(
                    "Service storage must be positive.");
        }

        if (requestIndicators == null ||
            requestIndicators.length == 0) {

            throw new IllegalArgumentException(
                    "Request indicators cannot be empty.");
        }

        this.serviceId = serviceId;
        this.storageSize = storageSize;
        this.requestIndicators = requestIndicators.clone();

        this.popularity = 0;
        this.cached = 0;

        validateRequestIndicators();
        calculatePopularity();
    }

    /*
     * Validate lambda_n^k.
     *
     * lambda_n^k belongs to {0,1}.
     */
    private void validateRequestIndicators() {

        for (int indicator : requestIndicators) {

            if (indicator != 0 && indicator != 1) {

                throw new IllegalArgumentException(
                        "Request indicators must be binary (0 or 1).");
            }
        }
    }

    /*
     * Equation (19):
     *
     * L_k = sum(lambda_n^k), n belongs to N
     */
    private void calculatePopularity() {

        popularity = 0;

        for (int indicator : requestIndicators) {

            popularity += indicator;
        }
    }

    public int getServiceId() {
        return serviceId;
    }

    public double getStorageSize() {
        return storageSize;
    }

    public int[] getRequestIndicators() {
        return requestIndicators.clone();
    }

    public int getPopularity() {
        return popularity;
    }

    public int getCached() {
        return cached;
    }

    /*
     * Set the binary caching decision.
     *
     * 1 = service cached in fog
     * 0 = service not cached in fog
     */
    public void setCached(int cached) {

        if (cached != 0 && cached != 1) {

            throw new IllegalArgumentException(
                    "Caching decision must be 0 or 1.");
        }

        this.cached = cached;
    }

    public boolean isCached() {
        return cached == 1;
    }

    @Override
    public String toString() {

        return "Service{" +
                "serviceId=" + serviceId +
                ", storageSize=" + storageSize +
                ", popularity=" + popularity +
                ", cached=" + cached +
                '}';
    }
}
