package org.fog.test.perfeval;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedList;
import java.util.List;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Pe;
import org.cloudbus.cloudsim.Storage;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.power.PowerHost;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;
import org.cloudbus.cloudsim.sdn.overbooking.BwProvisionerOverbooking;
import org.cloudbus.cloudsim.sdn.overbooking.PeProvisionerOverbooking;

import org.fog.application.AppEdge;
import org.fog.application.AppLoop;
import org.fog.application.Application;
import org.fog.application.selectivity.FractionalSelectivity;
import org.fog.entities.Actuator;
import org.fog.entities.FogBroker;
import org.fog.entities.FogDevice;
import org.fog.entities.FogDeviceCharacteristics;
import org.fog.entities.Sensor;
import org.fog.entities.Tuple;
import org.fog.placement.Controller;
import org.fog.placement.ModuleMapping;
import org.fog.placement.ModulePlacementMapping;
import org.fog.policy.AppModuleAllocationPolicy;
import org.fog.scheduler.StreamOperatorScheduler;
import org.fog.utils.FogLinearPowerModel;
import org.fog.utils.FogUtils;
import org.fog.utils.TimeKeeper;
import org.fog.utils.distribution.DeterministicDistribution;

public class DifferentSensorRate {

    static List<FogDevice> fogDevices =
            new ArrayList<FogDevice>();

    static List<Sensor> sensors =
            new ArrayList<Sensor>();

    static List<Actuator> actuators =
            new ArrayList<Actuator>();

    public static void main(String[] args) {

        System.out.println(
                "Starting Different Sensor Tuple Emission Rate Experiment...");

        try {

            int numUsers = 1;

            Calendar calendar =
                    Calendar.getInstance();

            boolean traceFlag = false;

            CloudSim.init(
                    numUsers,
                    calendar,
                    traceFlag);

            FogBroker broker =
                    new FogBroker("broker");

            int userId =
                    broker.getId();

            System.out.println("Initialising...");

            // Create cloud and fog devices
            createFogDevices();

            String appId =
                    "SensorRateApp";

            // Create application
            Application application =
                    createApplication(
                            appId,
                            userId);

            application.setUserId(userId);

            // Create sensors
            Sensor sensor1 =
                    new Sensor(
                            "Sensor-1",
                            "SENSOR_1",
                            userId,
                            appId,
                            new DeterministicDistribution(5));

            Sensor sensor2 =
                    new Sensor(
                            "Sensor-2",
                            "SENSOR_2",
                            userId,
                            appId,
                            new DeterministicDistribution(10));

            Sensor sensor3 =
                    new Sensor(
                            "Sensor-3",
                            "SENSOR_3",
                            userId,
                            appId,
                            new DeterministicDistribution(20));

            // Connect all sensors to fog node
            FogDevice fogNode =
                    getFogDevice("fog-node");

            sensor1.setGatewayDeviceId(
                    fogNode.getId());

            sensor2.setGatewayDeviceId(
                    fogNode.getId());

            sensor3.setGatewayDeviceId(
                    fogNode.getId());

            // Sensor-to-fog latency
            sensor1.setLatency(1.0);
            sensor2.setLatency(1.0);
            sensor3.setLatency(1.0);

            sensors.add(sensor1);
            sensors.add(sensor2);
            sensors.add(sensor3);

            // Create actuator
            Actuator actuator =
                    new Actuator(
                            "display",
                            userId,
                            appId,
                            "DISPLAY");

            actuator.setGatewayDeviceId(
                    fogNode.getId());

            actuator.setLatency(1.0);

            actuators.add(actuator);

            // Controller
            Controller controller =
                    new Controller(
                            "master-controller",
                            fogDevices,
                            sensors,
                            actuators);

            // Module mapping
            ModuleMapping moduleMapping =
                    ModuleMapping.createModuleMapping();

            moduleMapping.addModuleToDevice(
                    "processor",
                    "fog-node");

            // Submit application
            controller.submitApplication(
                    application,
                    new ModulePlacementMapping(
                            fogDevices,
                            application,
                            moduleMapping));

            TimeKeeper.getInstance()
                    .setSimulationStartTime(
                            Calendar.getInstance()
                                    .getTimeInMillis());

            System.out.println();
            System.out.println(
                    "==============================================");

            System.out.println(
                    "DIFFERENT SENSOR TUPLE EMISSION RATE");

            System.out.println(
                    "==============================================");

            System.out.println(
                    "Sensor-1 -> Tuple every 5 time units");

            System.out.println(
                    "Sensor-2 -> Tuple every 10 time units");

            System.out.println(
                    "Sensor-3 -> Tuple every 20 time units");

            System.out.println(
                    "==============================================");

            System.out.println(
                    "Cloud Device = cloud");

            System.out.println(
                    "Fog Device = fog-node");

            System.out.println(
                    "Total Sensors = 3");

            System.out.println(
                    "==============================================");

            // Start simulation
            CloudSim.startSimulation();

            CloudSim.stopSimulation();

            System.out.println();
            System.out.println(
                    "Simulation completed successfully.");

            System.out.println();
            System.out.println(
                    "==============================================");

            System.out.println(
                    "SENSOR EMISSION RATE SUMMARY");

            System.out.println(
                    "==============================================");

            System.out.println(
                    "Sensor-1 : 5 time units");

            System.out.println(
                    "Sensor-2 : 10 time units");

            System.out.println(
                    "Sensor-3 : 20 time units");

            System.out.println(
                    "==============================================");

        } catch (Exception e) {

            e.printStackTrace();

        }
    }


    // =====================================================
    // CREATE CLOUD AND FOG DEVICES
    // =====================================================

    private static void createFogDevices() {

        FogDevice cloud =
                createFogDevice(
                        "cloud",
                        10000,
                        16384,
                        10000,
                        10000,
                        0,
                        0.01,
                        200,
                        150);

        cloud.setParentId(-1);

        fogDevices.add(cloud);


        FogDevice fog =
                createFogDevice(
                        "fog-node",
                        4000,
                        8192,
                        5000,
                        5000,
                        1,
                        0.0,
                        150,
                        100);

        fog.setParentId(
                cloud.getId());

        fog.setUplinkLatency(10);

        fogDevices.add(fog);
    }


    // =====================================================
    // CREATE FOG DEVICE
    // =====================================================

    private static FogDevice createFogDevice(
            String nodeName,
            long mips,
            int ram,
            long upBw,
            long downBw,
            int level,
            double ratePerMips,
            double busyPower,
            double idlePower) {

        List<Pe> peList =
                new ArrayList<Pe>();

        peList.add(
                new Pe(
                        0,
                        new PeProvisionerOverbooking(
                                mips)));

        int hostId =
                FogUtils.generateEntityId();

        long storage = 1000000;

        int bw = 10000;

        PowerHost host =
                new PowerHost(
                        hostId,
                        new RamProvisionerSimple(ram),
                        new BwProvisionerOverbooking(bw),
                        storage,
                        peList,
                        new StreamOperatorScheduler(peList),
                        new FogLinearPowerModel(
                                busyPower,
                                idlePower));

        List<Host> hostList =
                new ArrayList<Host>();

        hostList.add(host);

        String arch = "x86";

        String os = "Linux";

        String vmm = "Xen";

        double timeZone = 10.0;

        double cost = 3.0;

        double costPerMem = 0.05;

        double costPerStorage = 0.001;

        double costPerBw = 0.0;

        LinkedList<Storage> storageList =
                new LinkedList<Storage>();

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
                        costPerBw);

        FogDevice fogDevice = null;

        try {

            fogDevice =
                    new FogDevice(
                            nodeName,
                            characteristics,
                            new AppModuleAllocationPolicy(
                                    hostList),
                            storageList,
                            10,
                            upBw,
                            downBw,
                            0,
                            ratePerMips);

        } catch (Exception e) {

            e.printStackTrace();
        }

        fogDevice.setLevel(level);

        return fogDevice;
    }


    // =====================================================
    // CREATE APPLICATION
    // =====================================================

    private static Application createApplication(
            String appId,
            int userId) {

        Application application =
                Application.createApplication(
                        appId,
                        userId);

        // Processor module
        application.addAppModule(
                "processor",
                10);


        // Sensor 1 -> Processor
        application.addAppEdge(
                "SENSOR_1",
                "processor",
                1000,
                1000,
                "SENSOR_1_DATA",
                Tuple.UP,
                AppEdge.SENSOR);


        // Sensor 2 -> Processor
        application.addAppEdge(
                "SENSOR_2",
                "processor",
                1000,
                1000,
                "SENSOR_2_DATA",
                Tuple.UP,
                AppEdge.SENSOR);


        // Sensor 3 -> Processor
        application.addAppEdge(
                "SENSOR_3",
                "processor",
                1000,
                1000,
                "SENSOR_3_DATA",
                Tuple.UP,
                AppEdge.SENSOR);


        // Processor -> Display
        application.addAppEdge(
                "processor",
                "DISPLAY",
                100,
                100,
                "DISPLAY_DATA",
                Tuple.DOWN,
                AppEdge.ACTUATOR);


        // Tuple mappings
        application.addTupleMapping(
                "processor",
                "SENSOR_1_DATA",
                "DISPLAY_DATA",
                new FractionalSelectivity(1.0));


        application.addTupleMapping(
                "processor",
                "SENSOR_2_DATA",
                "DISPLAY_DATA",
                new FractionalSelectivity(1.0));


        application.addTupleMapping(
                "processor",
                "SENSOR_3_DATA",
                "DISPLAY_DATA",
                new FractionalSelectivity(1.0));


        // Application loop
        final AppLoop loop =
                new AppLoop(
                        new ArrayList<String>() {{
                            add("processor");
                        }});

        List<AppLoop> loops =
                new ArrayList<AppLoop>();

        loops.add(loop);

        application.setLoops(loops);

        return application;
    }


    // =====================================================
    // GET FOG DEVICE
    // =====================================================

    private static FogDevice getFogDevice(
            String name) {

        for (FogDevice device : fogDevices) {

            if (device.getName().equals(name)) {

                return device;
            }
        }

        return null;
    }
}