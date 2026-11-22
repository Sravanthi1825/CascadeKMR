
package org.fog.test.basepaper.model;

public class Task {

    private final int taskId;
    private final double dataBits;
    private final double cpuCycles;

    private final double localFrequency;
    private final double localMaxFrequency;

    private final double fogFrequency;
    private final double fogMaxFrequency;

    private final double fogRate;
    private final double cloudRate;

    private final double fogPower;
    private final double cloudPower;

    private final int serviceId;

    private boolean fogServiceCached;

    private int localDecision;
    private int fogDecision;
    private int cloudDecision;

    public Task(
            int taskId,
            double dataBits,
            double cpuCycles,
            double localFrequency,
            double localMaxFrequency,
            double fogFrequency,
            double fogMaxFrequency,
            double fogRate,
            double cloudRate,
            double fogPower,
            double cloudPower,
            int serviceId) {

        if (dataBits <= 0 || cpuCycles <= 0 ||
            localFrequency <= 0 || localMaxFrequency <= 0 ||
            fogFrequency <= 0 || fogMaxFrequency <= 0 ||
            fogRate <= 0 || cloudRate <= 0 ||
            fogPower < 0 || cloudPower < 0) {

            throw new IllegalArgumentException(
                    "Invalid task parameters.");
        }

        if (localFrequency > localMaxFrequency ||
            fogFrequency > fogMaxFrequency) {

            throw new IllegalArgumentException(
                    "CPU allocation exceeds maximum capacity.");
        }

        this.taskId = taskId;
        this.dataBits = dataBits;
        this.cpuCycles = cpuCycles;
        this.localFrequency = localFrequency;
        this.localMaxFrequency = localMaxFrequency;
        this.fogFrequency = fogFrequency;
        this.fogMaxFrequency = fogMaxFrequency;
        this.fogRate = fogRate;
        this.cloudRate = cloudRate;
        this.fogPower = fogPower;
        this.cloudPower = cloudPower;
        this.serviceId = serviceId;

        this.fogServiceCached = false;
        this.localDecision = 0;
        this.fogDecision = 0;
        this.cloudDecision = 0;
    }

    public int getTaskId() {
        return taskId;
    }

    public double getDataBits() {
        return dataBits;
    }

    public double getCpuCycles() {
        return cpuCycles;
    }

    public double getLocalFrequency() {
        return localFrequency;
    }

    public double getLocalMaxFrequency() {
        return localMaxFrequency;
    }

    public double getFogFrequency() {
        return fogFrequency;
    }

    public double getFogMaxFrequency() {
        return fogMaxFrequency;
    }

    public double getFogRate() {
        return fogRate;
    }

    public double getCloudRate() {
        return cloudRate;
    }

    public double getFogPower() {
        return fogPower;
    }

    public double getCloudPower() {
        return cloudPower;
    }

    public int getServiceId() {
        return serviceId;
    }

    public boolean isFogServiceCached() {
        return fogServiceCached;
    }

    public void setFogServiceCached(boolean cached) {
        this.fogServiceCached = cached;
    }

    public int getLocalDecision() {
        return localDecision;
    }

    public int getFogDecision() {
        return fogDecision;
    }

    public int getCloudDecision() {
        return cloudDecision;
    }

    public void setAllocation(
            int local,
            int fog,
            int cloud) {

        if ((local != 0 && local != 1) ||
            (fog != 0 && fog != 1) ||
            (cloud != 0 && cloud != 1)) {

            throw new IllegalArgumentException(
                    "Allocation values must be binary.");
        }

        if (local + fog + cloud != 1) {
            throw new IllegalArgumentException(
                    "Exactly one allocation decision is required.");
        }

        this.localDecision = local;
        this.fogDecision = fog;
        this.cloudDecision = cloud;
    }
}
