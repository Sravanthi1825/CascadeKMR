
package org.fog.test;

import java.util.ArrayList;
import java.util.List;

public class LabAssignment6 {

    // Represents an Edge/Fog node
    static class FogNode {
        String name;
        double latency;
        double availableMips;

        FogNode(String name, double latency, double availableMips) {
            this.name = name;
            this.latency = latency;
            this.availableMips = availableMips;
        }

        // Check whether enough CPU resources are available
        boolean hasResources(double requiredMips) {
            return availableMips >= requiredMips;
        }
    }

    // Represents an application module
    static class Module {
        String name;
        double requiredMips;

        Module(String name, double requiredMips) {
            this.name = name;
            this.requiredMips = requiredMips;
        }
    }

    // Choose the lowest-latency node with sufficient resources
    public static FogNode selectNode(
            List<FogNode> nodes, double requiredMips) {

        FogNode bestNode = null;

        for (FogNode node : nodes) {

            if (!node.hasResources(requiredMips)) {
                System.out.println(node.name
                        + " rejected: insufficient resources");
                continue;
            }

            if (bestNode == null ||
                    node.latency < bestNode.latency) {
                bestNode = node;
            }
        }

        return bestNode;
    }

    // Place one module and reserve its CPU resources
    public static boolean placeModule(
            List<FogNode> nodes, Module module) {

        FogNode selected = selectNode(nodes, module.requiredMips);

        if (selected == null) {
            System.out.println("Could not place module: " + module.name);
            System.out.println();
            return false;
        }

        selected.availableMips -= module.requiredMips;

        System.out.println("Module: " + module.name);
        System.out.println("Selected node: " + selected.name);
        System.out.println("Estimated latency: " + selected.latency);
        System.out.println("Remaining MIPS: " + selected.availableMips);
        System.out.println();

        return true;
    }

    public static void main(String[] args) {

        List<FogNode> nodes = new ArrayList<>();

        // Node name, estimated latency, available CPU capacity
        nodes.add(new FogNode("Edge1", 2.0, 2000));
        nodes.add(new FogNode("Edge2", 5.0, 3000));
        nodes.add(new FogNode("Edge3", 1.0, 500));
        nodes.add(new FogNode("Gateway1", 8.0, 4000));
        nodes.add(new FogNode("Gateway2", 7.0, 4000));
        nodes.add(new FogNode("Cloud", 20.0, 10000));

        // Application modules and their CPU requirements
        List<Module> modules = new ArrayList<>();

        modules.add(new Module("data_collector", 1000));
        modules.add(new Module("data_processor", 1500));
        modules.add(new Module("data_analyzer", 1000));

        System.out.println("Assignment 7");
        System.out.println("Latency-Aware and Resource-Aware Placement");
        System.out.println("==========================================");

        int placed = 0;

        for (Module module : modules) {
            if (placeModule(nodes, module)) {
                placed++;
            }
        }

        System.out.println("Placement Summary");
        System.out.println("-----------------");
        System.out.println("Total modules: " + modules.size());
        System.out.println("Successfully placed: " + placed);
        System.out.println("Failed placements: "
                + (modules.size() - placed));

        System.out.println();
        System.out.println("Final Node Resources:");

        for (FogNode node : nodes) {
            System.out.println(node.name + ": "
                    + node.availableMips + " MIPS available");
        }
    }
}
