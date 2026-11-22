
package org.fog.test.cascadekmr;

public class ServiceMigration {

    public boolean migrateService(
            FogNodeCreator.FogNode currentNode,
            FogNodeCreator.FogNode targetNode,
            double cpuRequired,
            double ramRequired) {

        if (currentNode == null || targetNode == null) {
            System.out.println("Migration failed: Invalid node.");
            return false;
        }

        if (currentNode == targetNode) {
            System.out.println("Migration skipped: Same node.");
            return false;
        }

        if (!targetNode.isAvailable() ||
            targetNode.isServiceHosted() ||
            targetNode.isReplicaHosted()) {

            System.out.println(
                "Migration failed: Target node unavailable.");
            return false;
        }

        boolean allocated =
                targetNode.allocateResources(
                    cpuRequired, ramRequired);

        if (!allocated) {
            System.out.println(
                "Migration failed: Insufficient resources.");
            return false;
        }

        currentNode.releaseResources(
            cpuRequired, ramRequired);

        currentNode.setServiceHosted(false);
        targetNode.setServiceHosted(true);

        System.out.println(
            "Service migrated: " +
            currentNode.getName() + " -> " +
            targetNode.getName());

        return true;
    }
}
