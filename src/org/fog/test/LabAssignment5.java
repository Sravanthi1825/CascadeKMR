package org.fog.test;

import java.util.ArrayList;
import java.util.List;

public class LabAssignment5 {

    static class FogNode {
        String name;
        double x, y, mips;
        int clusterId;
        boolean clusterHead;
        String gatewayName;

        FogNode(String name, double x, double y, double mips) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.mips = mips;
            this.clusterId = -1;
            this.clusterHead = false;
            this.gatewayName = null;
        }
    }

    static class Gateway {
        String name;
        double x, y;

        Gateway(String name, double x, double y) {
            this.name = name;
            this.x = x;
            this.y = y;
        }
    }

    static double calculateDistance(FogNode a, FogNode b) {
        double dx = a.x - b.x;
        double dy = a.y - b.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    static double gatewayDistance(FogNode node, Gateway gateway) {
        double dx = node.x - gateway.x;
        double dy = node.y - gateway.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    static Gateway findNearestGateway(
            FogNode node, List<Gateway> gateways) {
        Gateway nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (Gateway gateway : gateways) {
            double distance = gatewayDistance(node, gateway);
            if (distance < minDistance) {
                minDistance = distance;
                nearest = gateway;
            }
        }
        return nearest;
    }

    static void connectGateways(
            List<FogNode> nodes, List<Gateway> gateways) {
        System.out.println("\nFOG DEVICE TO GATEWAY CONNECTIONS");

        for (FogNode node : nodes) {
            Gateway gateway = findNearestGateway(node, gateways);

            if (gateway != null) {
                node.gatewayName = gateway.name;
                System.out.printf(
                    "%s -> %s (Distance: %.2f)%n",
                    node.name, gateway.name,
                    gatewayDistance(node, gateway)
                );
            }
        }
    }

    static void createClusters(List<FogNode> nodes, double threshold) {
        int clusterNumber = 0;

        for (FogNode node : nodes) {
            if (node.clusterId != -1) {
                continue;
            }

            clusterNumber++;
            node.clusterId = clusterNumber;

            for (FogNode other : nodes) {
                if (other.clusterId == -1
                        && calculateDistance(node, other) <= threshold) {
                    other.clusterId = clusterNumber;
                }
            }
        }

        for (int cluster = 1; cluster <= clusterNumber; cluster++) {
            FogNode head = null;

            for (FogNode node : nodes) {
                if (node.clusterId == cluster
                        && (head == null || node.mips > head.mips)) {
                    head = node;
                }
            }

            if (head != null) {
                head.clusterHead = true;
            }
        }
    }

    static FogNode getClusterHead(List<FogNode> nodes, int clusterId) {
        for (FogNode node : nodes) {
            if (node.clusterId == clusterId && node.clusterHead) {
                return node;
            }
        }
        return null;
    }

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println(" LabAssignment 5 - FOG NODE CLUSTERING");
        System.out.println("========================================");

        List<FogNode> nodes = new ArrayList<FogNode>();

        nodes.add(new FogNode("FogNode1", 100, 100, 2000));
        nodes.add(new FogNode("FogNode2", 150, 120, 4000));
        nodes.add(new FogNode("FogNode3", 180, 150, 3000));
        nodes.add(new FogNode("FogNode4", 500, 500, 2500));
        nodes.add(new FogNode("FogNode5", 530, 520, 4500));
        nodes.add(new FogNode("FogNode6", 560, 550, 3500));

        List<Gateway> gateways = new ArrayList<Gateway>();
        gateways.add(new Gateway("Gateway1", 150, 130));
        gateways.add(new Gateway("Gateway2", 520, 520));

        System.out.println("\nFOG NODE CONFIGURATION");
        for (FogNode node : nodes) {
            System.out.printf(
                "%s Position=(%.0f, %.0f), MIPS=%.0f%n",
                node.name, node.x, node.y, node.mips
            );
        }

        connectGateways(nodes, gateways);

        double threshold = 100.0;
        System.out.println("\nClustering threshold = " + threshold);
        createClusters(nodes, threshold);

        System.out.println("\nFOG CLUSTERS");
        int totalClusters = 0;
        for (FogNode node : nodes) {
            totalClusters = Math.max(totalClusters, node.clusterId);
        }

        for (int c = 1; c <= totalClusters; c++) {
            System.out.println("\nCluster " + c);

            for (FogNode node : nodes) {
                if (node.clusterId == c) {
                    System.out.printf(
                        "%s - %s, MIPS=%.0f, Gateway=%s%n",
                        node.name,
                        node.clusterHead ? "CLUSTER HEAD" : "MEMBER",
                        node.mips,
                        node.gatewayName
                    );
                }
            }
        }

        System.out.println("\nTASK ROUTING");
        for (FogNode node : nodes) {
            FogNode head = getClusterHead(nodes, node.clusterId);

            if (head != null) {
                System.out.printf(
                    "%s -> %s -> %s -> Cloud%n",
                    node.name, head.name, head.gatewayName
                );
            }
        }

        System.out.println("\n========================================");
        System.out.println(" SIMULATION COMPLETED SUCCESSFULLY");
        System.out.println("========================================");
    }
}