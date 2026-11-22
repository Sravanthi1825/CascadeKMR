
package org.fog.test.cascadekmr;

public class ServiceReplication {

    public boolean replicateService(
            FogNodeCreator.FogNode targetNode,
            double cpuRequired,
            double ramRequired) {

        if (targetNode == null) {
            System.out.println("Replication failed: Invalid node.");
            return false;
        }

        if (!targetNode.isAvailable() ||
            targetNode.isServiceHosted() ||
            targetNode.isReplicaHosted()) {

            System.out.println(
                "Replication failed: Target node unavailable.");
            return false;
        }

        boolean allocated =
                targetNode.allocateResources(
                    cpuRequired, ramRequired);

        if (!allocated) {
            System.out.println(
                "Replication failed: Insufficient resources.");
            return false;
        }

        targetNode.setReplicaHosted(true);

        System.out.println(
            "Replica created on " + targetNode.getName());

        return true;
    }
}
