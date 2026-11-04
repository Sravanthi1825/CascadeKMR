package org.fog.test;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Log;
import org.cloudbus.cloudsim.Pe;
import org.cloudbus.cloudsim.Storage;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.power.PowerHost;
import org.cloudbus.cloudsim.provisioners.BwProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.PeProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;

import org.fog.entities.FogDevice;
import org.fog.entities.FogDeviceCharacteristics;
import org.fog.policy.AppModuleAllocationPolicy;
import org.fog.scheduler.StreamOperatorScheduler;
import org.fog.utils.FogLinearPowerModel;
import org.fog.utils.FogUtils;

public class LabAssignment4 {

    static List<FogDevice> fogDevices =
            new ArrayList<FogDevice>();

    public static void main(String[] args) {

        Log.printLine("Starting iFogSim2 Experiment 4...");
        Log.printLine("Initialising...");

        // STEP 4: Initialize CloudSim
        try {
            CloudSim.init(
                    1,
                    Calendar.getInstance(),
                    false
            );

            Log.printLine(
                    "CloudSim initialized successfully."
            );

        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        // STEP 5: Create Fog Devices
        FogDevice mobileFogNode = createFogDevice(
                "mobile_fog_node",
                3000,
                4096,
                10000,
                10000,
                1,
                0.01
        );

        FogDevice fogNode2 = createFogDevice(
                "fog_node_2",
                2500,
                4096,
                10000,
                10000,
                1,
                0.01
        );

        FogDevice fogNode3 = createFogDevice(
                "fog_node_3",
                2000,
                2048,
                10000,
                10000,
                1,
                0.01
        );

        fogDevices.add(mobileFogNode);
        fogDevices.add(fogNode2);
        fogDevices.add(fogNode3);

        Log.printLine("");
        Log.printLine(
                "Three Fog devices created successfully."
        );

        Log.printLine(
                mobileFogNode.getName()
                + " : 3000 MIPS, 4096 MB RAM"
        );

        Log.printLine(
                fogNode2.getName()
                + " : 2500 MIPS, 4096 MB RAM"
        );

        Log.printLine(
                fogNode3.getName()
                + " : 2000 MIPS, 2048 MB RAM"
        );

        // STEP 6: Select Mobile Fog Device
        FogDevice selectedMobileNode =
                fogDevices.get(0);

        Log.printLine("");

        Log.printLine(
                "Mobile Fog node selected: "
                + selectedMobileNode.getName()
        );

        // STEP 7: Assign Initial Coordinate
        double x = 10;
        double y = 10;

        Log.printLine("");

        Log.printLine(
                "Initial position of mobile_fog_node : ("
                + x + ", " + y + ")"
        );

        // STEP 8: Simulate Mobility
        Log.printLine("");

        Log.printLine(
                "FOG DEVICE MOBILITY"
        );

        Log.printLine(
                "------------------------------------------"
        );

        for (int time = 1; time <= 5; time++) {

            x = x + 10;
            y = y + 5;

            Log.printLine(
                    "Time " + (time * 10)
                    + " -> mobile_fog_node position : ("
                    + x + ", " + y + ")"
            );
        }

        // STEP 9: Record Position
        Log.printLine("");

        Log.printLine(
                "Mobile Fog node position recording completed."
        );

        // STEP 10: Create Fog Device Cluster
        List<FogDevice> fogCluster =
                new ArrayList<FogDevice>();

        fogCluster.add(mobileFogNode);
        fogCluster.add(fogNode2);
        fogCluster.add(fogNode3);

        Log.printLine("");

        Log.printLine(
                "FOG DEVICE CLUSTER"
        );

        Log.printLine(
                "------------------------------------------"
        );

        Log.printLine(
                "Cluster created successfully."
        );

        Log.printLine(
                "Cluster members:"
        );

        Log.printLine(
                "1. " + mobileFogNode.getName()
        );

        Log.printLine(
                "2. " + fogNode2.getName()
        );

        Log.printLine(
                "3. " + fogNode3.getName()
        );

        Log.printLine(
                "Total cluster members: "
                + fogCluster.size()
        );

        // STEP 11: Select Cluster Head
        FogDevice clusterHead =
                mobileFogNode;

        Log.printLine("");

        Log.printLine(
                "CLUSTER HEAD"
        );

        Log.printLine(
                "------------------------------------------"
        );

        Log.printLine(
                "Cluster head selected: "
                + clusterHead.getName()
        );

        // STEP 12: Display Cluster Information
        Log.printLine("");

        Log.printLine(
                "CLUSTER INFORMATION"
        );

        Log.printLine(
                "------------------------------------------"
        );

        Log.printLine(
                "Fog devices in the cluster:"
        );

        for (int i = 0;
             i < fogCluster.size();
             i++) {

            Log.printLine(
                    (i + 1)
                    + ". "
                    + fogCluster.get(i).getName()
            );
        }

        Log.printLine(
                "Total number of cluster members: "
                + fogCluster.size()
        );

        // STEP 13: Start CloudSim Simulation
        Log.printLine("");

        Log.printLine(
                "STARTING CLOUDSIM SIMULATION"
        );

        Log.printLine(
                "------------------------------------------"
        );

        try {

            CloudSim.startSimulation();

            Log.printLine(
                    "CloudSim simulation started successfully."
            );

        } catch (Exception e) {

            e.printStackTrace();
        }

        // STEP 14: Stop CloudSim Simulation
        Log.printLine("");

        Log.printLine(
                "STOPPING CLOUDSIM SIMULATION"
        );

        Log.printLine(
                "------------------------------------------"
        );

        try {

            CloudSim.stopSimulation();

            Log.printLine(
                    "CloudSim simulation stopped successfully."
            );

        } catch (Exception e) {

            e.printStackTrace();
        }

        // STEP 15: Display Final Information
        Log.printLine("");

        Log.printLine(
                "FINAL EXPERIMENT INFORMATION"
        );

        Log.printLine(
                "------------------------------------------"
        );

        Log.printLine(
                "Final position of mobile_fog_node : ("
                + x + ", " + y + ")"
        );

        Log.printLine("");

        Log.printLine(
                "Cluster information:"
        );

        Log.printLine(
                "Cluster head: "
                + clusterHead.getName()
        );

        Log.printLine(
                "Cluster members:"
        );

        for (int i = 0;
             i < fogCluster.size();
             i++) {

            Log.printLine(
                    (i + 1)
                    + ". "
                    + fogCluster.get(i).getName()
            );
        }

        Log.printLine(
                "Total cluster members: "
                + fogCluster.size()
        );

        Log.printLine("");

        Log.printLine(
                "Experiment 4 completed successfully."
        );
    }

    // Create Fog Device
    private static FogDevice createFogDevice(
            String name,
            long mips,
            int ram,
            long upBw,
            long downBw,
            int level,
            double ratePerMips) {

        List<Pe> peList =
                new ArrayList<Pe>();

        peList.add(
                new Pe(
                        0,
                        new PeProvisionerSimple(mips)
                )
        );

        int hostId =
                FogUtils.generateEntityId();

        PowerHost host =
                new PowerHost(
                        hostId,
                        new RamProvisionerSimple(ram),
                        new BwProvisionerSimple(10000),
                        1000000,
                        peList,
                        new StreamOperatorScheduler(
                                peList
                        ),
                        new FogLinearPowerModel(
                                107.339,
                                83.4333
                        )
                );

        List<Host> hostList =
                new ArrayList<Host>();

        hostList.add(host);

        FogDeviceCharacteristics characteristics =
                new FogDeviceCharacteristics(
                        "x86",
                        "Linux",
                        "Xen",
                        host,
                        10.0,
                        3.0,
                        0.05,
                        0.001,
                        0
                );

        FogDevice fogDevice = null;

        try {

            fogDevice =
                    new FogDevice(
                            name,
                            characteristics,
                            new AppModuleAllocationPolicy(
                                    hostList
                            ),
                            new ArrayList<Storage>(),
                            10,
                            upBw,
                            downBw,
                            0,
                            ratePerMips
                    );

        } catch (Exception e) {

            e.printStackTrace();
        }

        fogDevice.setLevel(level);

        return fogDevice;
    }
}