
package org.fog.test.cascadekmr;

import java.util.ArrayList;
import java.util.List;

public class FogNodeCreator {

    public static class FogNode {

        private String name;
        private double x, y;

        double cpu, ram, bandwidth, energy;

        private double storage;
        private double cpuUsed, ramUsed, storageUsed;

        private double failureProbability;
        private boolean available;
        private boolean serviceHosted;
        private boolean replicaHosted;

        public FogNode(String name, double x, double y,
                       double cpu, double ram,
                       double bandwidth, double energy) {

            this(name, x, y, cpu, ram, bandwidth,
                 energy, 10000, 0.01);
        }

        public FogNode(String name, double x, double y,
                       double cpu, double ram,
                       double bandwidth, double energy,
                       double storage, double failureProbability) {

            this.name = name;
            this.x = x;
            this.y = y;
            this.cpu = cpu;
            this.ram = ram;
            this.bandwidth = bandwidth;
            this.energy = energy;
            this.storage = storage;
            this.failureProbability = failureProbability;

            available = true;
        }

        public String getName() { return name; }
        public double getX() { return x; }
        public double getY() { return y; }
        public double getCpu() { return cpu; }
        public double getRam() { return ram; }
        public double getBandwidth() { return bandwidth; }
        public double getEnergy() { return energy; }
        public double getStorage() { return storage; }

        public double getCpuUsed() { return cpuUsed; }
        public double getRamUsed() { return ramUsed; }
        public double getStorageUsed() { return storageUsed; }

        public double getAvailableCPU() {
            return cpu - cpuUsed;
        }

        public double getAvailableRAM() {
            return ram - ramUsed;
        }

        public double getAvailableStorage() {
            return storage - storageUsed;
        }

        public double getFailureProbability() {
            return failureProbability;
        }

        public void setFailureProbability(double probability) {
            failureProbability = Math.max(0,
                    Math.min(1, probability));
        }

        public void setBandwidth(double bandwidth) {
            this.bandwidth = Math.max(0, bandwidth);
        }

        public boolean isAvailable() {
            return available;
        }

        public void setAvailable(boolean available) {
            this.available = available;
        }

        public boolean isServiceHosted() {
            return serviceHosted;
        }

        public void setServiceHosted(boolean value) {
            serviceHosted = value;
        }

        public boolean isReplicaHosted() {
            return replicaHosted;
        }

        public void setReplicaHosted(boolean value) {
            replicaHosted = value;
        }

        public boolean allocateResources(double cpuRequired,
                                         double ramRequired) {

            return allocateResources(cpuRequired, ramRequired, 0);
        }

        public boolean allocateResources(double cpuRequired,
                                         double ramRequired,
                                         double storageRequired) {

            if (!available ||
                getAvailableCPU() < cpuRequired ||
                getAvailableRAM() < ramRequired ||
                getAvailableStorage() < storageRequired) {
                return false;
            }

            cpuUsed += cpuRequired;
            ramUsed += ramRequired;
            storageUsed += storageRequired;

            return true;
        }

        public void releaseResources(double cpuRequired,
                                     double ramRequired) {

            releaseResources(cpuRequired, ramRequired, 0);
        }

        public void releaseResources(double cpuRequired,
                                     double ramRequired,
                                     double storageRequired) {

            cpuUsed = Math.max(0, cpuUsed - cpuRequired);
            ramUsed = Math.max(0, ramUsed - ramRequired);
            storageUsed = Math.max(0, storageUsed - storageRequired);
        }

        public double getCPUUtilization() {
            return cpu == 0 ? 0 : (cpuUsed / cpu) * 100;
        }

        public double getRAMUtilization() {
            return ram == 0 ? 0 : (ramUsed / ram) * 100;
        }

        public double getStorageUtilization() {
            return storage == 0 ? 0 : (storageUsed / storage) * 100;
        }

        public void displayInformation() {
            System.out.println(
                name + " | CPU: " + getCPUUtilization() +
                "% | RAM: " + getRAMUtilization() +
                "% | Bandwidth: " + bandwidth +
                " | Failure probability: " + failureProbability +
                " | Available: " + available
            );
        }
    }

    public static List<FogNode> createFogNodes() {

        List<FogNode> nodes = new ArrayList<>();

        FogNode f1 = new FogNode(
            "F1", 20, 20, 4000, 4096, 10000, 100,
            10000, 0.02);

        FogNode f2 = new FogNode(
            "F2", 50, 30, 4000, 4096, 10000, 90,
            10000, 0.03);

        FogNode f3 = new FogNode(
            "F3", 80, 50, 4000, 4096, 10000, 80,
            10000, 0.05);

        FogNode f4 = new FogNode(
            "F4", 100, 80, 4000, 4096, 10000, 70,
            10000, 0.08);

        f1.allocateResources(1000, 1024, 500);
        f1.setServiceHosted(true);

        nodes.add(f1);
        nodes.add(f2);
        nodes.add(f3);
        nodes.add(f4);

        return nodes;
    }
}
