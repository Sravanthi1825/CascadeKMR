
package org.fog.test.cascadekmr;

public class DroneApplication {

    private double dataSize = 500;
    private double cpuLength = 1000;

    private double requiredCPU = 1000;
    private double requiredRAM = 1024;
    private double requiredBandwidth = 1000;
    private double requiredStorage = 500;

    private double servicePriority = 5;
    private double slaDeadline = 100;

    public void generateTuple() {
        System.out.println("Drone data tuple generated.");
    }

    public double calculateTransmissionDelay(double bandwidth) {
        if (bandwidth <= 0) {
            return Double.POSITIVE_INFINITY;
        }

        return dataSize / bandwidth;
    }

    public double calculateProcessingTime(double mips) {
        if (mips <= 0) {
            return Double.POSITIVE_INFINITY;
        }

        return cpuLength / mips;
    }

    public double calculateEndToEndLatency(
            double networkDelay,
            double processingDelay,
            double queueDelay) {

        return networkDelay + processingDelay + queueDelay;
    }

    public double getDataSize() { return dataSize; }
    public double getCpuLength() { return cpuLength; }

    public double getRequiredCPU() { return requiredCPU; }
    public double getRequiredRAM() { return requiredRAM; }
    public double getRequiredBandwidth() { return requiredBandwidth; }
    public double getRequiredStorage() { return requiredStorage; }

    public double getServicePriority() { return servicePriority; }
    public double getSlaDeadline() { return slaDeadline; }

    public void setDataSize(double value) {
        dataSize = Math.max(0, value);
    }

    public void setCpuLength(double value) {
        cpuLength = Math.max(0, value);
    }

    public void setRequiredBandwidth(double value) {
        requiredBandwidth = Math.max(0, value);
    }

    public void setServicePriority(double value) {
        servicePriority = Math.max(1, Math.min(10, value));
    }

    public void setSlaDeadline(double value) {
        slaDeadline = Math.max(0, value);
    }
}
