
package org.fog.test.stem.topology;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Pe;
import org.cloudbus.cloudsim.Storage;
import org.cloudbus.cloudsim.VmAllocationPolicy;
import org.cloudbus.cloudsim.power.PowerHost;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;
import org.cloudbus.cloudsim.sdn.overbooking.BwProvisionerOverbooking;
import org.cloudbus.cloudsim.sdn.overbooking.PeProvisionerOverbooking;

import org.fog.entities.FogDevice;
import org.fog.entities.FogDeviceCharacteristics;
import org.fog.entities.Sensor;
import org.fog.policy.AppModuleAllocationPolicy;
import org.fog.scheduler.StreamOperatorScheduler;
import org.fog.utils.FogLinearPowerModel;
import org.fog.utils.FogUtils;
import org.fog.utils.distribution.DeterministicDistribution;

public class FogTopology {

    public static final String APP_ID = "STEM_APP";

    // Lists of simulation devices
    private static List<FogDevice> fogDevices = new ArrayList<>();
    private static List<Sensor> sensors = new ArrayList<>();

    // =========================================
    // CREATE COMPLETE FOG TOPOLOGY
    // =========================================

    public static List<FogDevice> createFogDevices() throws Exception {

        fogDevices.clear();

        // 1. CLOUD NODE
        FogDevice cloud = createFogDevice(
                "cloud",
                44800,
                40000,
                10000,
                10000,
                0,
                0.01,
                1648,
                1332
        );

        cloud.setParentId(-1);
        fogDevices.add(cloud);

        // 2. GATEWAY 1
        FogDevice gateway1 = createFogDevice(
                "gateway-1",
                4000,
                4000,
                10000,
                10000,
                1,
                0.0,
                107.339,
                83.4333
        );

        gateway1.setParentId(cloud.getId());
        gateway1.setUplinkLatency(100);
        fogDevices.add(gateway1);

        // 3. GATEWAY 2
        FogDevice gateway2 = createFogDevice(
                "gateway-2",
                4000,
                4000,
                10000,
                10000,
                1,
                0.0,
                107.339,
                83.4333
        );

        gateway2.setParentId(cloud.getId());
        gateway2.setUplinkLatency(100);
        fogDevices.add(gateway2);

        // 4. EDGE NODE 1
        FogDevice fog1 = createFogDevice(
                "fog-1",
                2000,
                2048,
                10000,
                10000,
                2,
                0.0,
                87.53,
                82.44
        );

        fog1.setParentId(gateway1.getId());
        fog1.setUplinkLatency(2);
        fogDevices.add(fog1);

        // 5. EDGE NODE 2
        FogDevice fog2 = createFogDevice(
                "fog-2",
                2000,
                2048,
                10000,
                10000,
                2,
                0.0,
                87.53,
                82.44
        );

        fog2.setParentId(gateway1.getId());
        fog2.setUplinkLatency(2);
        fogDevices.add(fog2);

        // 6. EDGE NODE 3
        FogDevice fog3 = createFogDevice(
                "fog-3",
                2000,
                2048,
                10000,
                10000,
                2,
                0.0,
                87.53,
                82.44
        );

        fog3.setParentId(gateway2.getId());
        fog3.setUplinkLatency(2);
        fogDevices.add(fog3);

        System.out.println("----------------------------------");
        System.out.println("STEM FOG TOPOLOGY CREATED");
        System.out.println("----------------------------------");

        System.out.println("Cloud Nodes: 1");
        System.out.println("Gateway Nodes: 2");
        System.out.println("Edge Nodes: 3");
        System.out.println("Total Fog Devices: " + fogDevices.size());

        return fogDevices;
    }

    // =========================================
    // CREATE FIVE SOFTWARE-BASED SENSORS
    // =========================================

    public static List<Sensor> createSensors(int userId) {

        sensors.clear();

        FogDevice fog1 = getDevice("fog-1");
        FogDevice fog2 = getDevice("fog-2");
        FogDevice fog3 = getDevice("fog-3");

        addSensor("temperature-sensor",
                "TEMPERATURE", userId, fog1, 5.0);

        addSensor("humidity-sensor",
                "HUMIDITY", userId, fog1, 5.0);

        addSensor("pressure-sensor",
                "PRESSURE", userId, fog2, 5.0);

        addSensor("vibration-sensor",
                "VIBRATION", userId, fog2, 5.0);

        addSensor("emi-indicator",
                "EMI_INDICATOR", userId, fog3, 5.0);

        System.out.println("----------------------------------");
        System.out.println("STEM SENSORS CREATED");
        System.out.println("----------------------------------");

        System.out.println("Total Sensors: " + sensors.size());

        return sensors;
    }

    // =========================================
    // ADD INDIVIDUAL SENSOR
    // =========================================

    private static void addSensor(
            String name,
            String tupleType,
            int userId,
            FogDevice gateway,
            double interval) {

        Sensor sensor = new Sensor(
                name,
                tupleType,
                userId,
                APP_ID,
                new DeterministicDistribution(interval)
        );

        sensor.setGatewayDeviceId(gateway.getId());
        sensor.setLatency(1.0);

        sensors.add(sensor);
    }

    // =========================================
    // FIND FOG DEVICE BY NAME
    // =========================================

    private static FogDevice getDevice(String name) {

        for (FogDevice device : fogDevices) {

            if (device.getName().equals(name)) {
                return device;
            }
        }

        throw new IllegalStateException(
                "Fog device not found: " + name
        );
    }

    // =========================================
    // CREATE INDIVIDUAL FOG DEVICE
    // =========================================

    private static FogDevice createFogDevice(
            String nodeName,
            long mips,
            int ram,
            long upBw,
            long downBw,
            int level,
            double ratePerMips,
            double busyPower,
            double idlePower) throws Exception {

        List<Pe> peList = new ArrayList<>();

        peList.add(
                new Pe(
                        0,
                        new PeProvisionerOverbooking(mips)
                )
        );

        int hostId = FogUtils.generateEntityId();

        long storage = 1000000;
        int bw = 10000;

        PowerHost host = new PowerHost(
                hostId,
                new RamProvisionerSimple(ram),
                new BwProvisionerOverbooking(bw),
                storage,
                peList,
                new StreamOperatorScheduler(peList),
                new FogLinearPowerModel(busyPower, idlePower)
        );

        List<Host> hostList = new ArrayList<>();
        hostList.add(host);

        String arch = "x86";
        String os = "Linux";
        String vmm = "Xen";

        double timeZone = 10.0;
        double cost = 3.0;
        double costPerMem = 0.05;
        double costPerStorage = 0.001;
        double costPerBw = 0.0;

        FogDeviceCharacteristics characteristics =
                new FogDeviceCharacteristics(
                        arch,
                        os,
                        vmm,
                        host,
                        timeZone,
                        cost,
                        costPerMem,
                        costPerStorage,
                        costPerBw
                );

        VmAllocationPolicy vmPolicy =
                new AppModuleAllocationPolicy(hostList);

        FogDevice device = new FogDevice(
                nodeName,
                characteristics,
                vmPolicy,
                new LinkedList<Storage>(),
                10,
                upBw,
                downBw,
                0,
                ratePerMips
        );

        device.setLevel(level);

        return device;
    }

}
