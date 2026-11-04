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
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;
import org.cloudbus.cloudsim.sdn.overbooking.BwProvisionerOverbooking;
import org.cloudbus.cloudsim.sdn.overbooking.PeProvisionerOverbooking;

import org.fog.application.AppEdge;
import org.fog.application.AppLoop;
import org.fog.application.Application;
import org.fog.application.selectivity.FractionalSelectivity;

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


public class LabAssignment3 {

    static List<FogDevice> fogDevices =
            new ArrayList<FogDevice>();

    static List<Sensor> sensors =
            new ArrayList<Sensor>();

    static Application application;


    public static void main(String[] args) {

        Log.printLine(
                "Starting iFogSim2 Experiment 3..."
        );

        Log.printLine(
                "Initialising..."
        );


        // =====================================================
        // STEP 4: INITIALIZE CLOUDSIM
        // =====================================================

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


        // =====================================================
        // STEP 5: CREATE CLOUD AND FOG DEVICES
        // =====================================================

        FogDevice cloud = createFogDevice(
                "cloud",
                44800,
                40000,
                10000,
                10000,
                0,
                0.01,
                16 * 103,
                16 * 83
        );


        FogDevice fogNode = createFogDevice(
                "fog-node",
                2800,
                4000,
                10000,
                10000,
                1,
                0.01,
                107.339,
                83.4333
        );


        cloud.setParentId(-1);

        fogNode.setParentId(
                cloud.getId()
        );

        fogNode.setUplinkLatency(100);


        fogDevices.add(cloud);
        fogDevices.add(fogNode);


        Log.printLine(
                "Cloud device created: "
                + cloud.getName()
        );

        Log.printLine(
                "Fog device created: "
                + fogNode.getName()
        );

        Log.printLine(
                "Fog node parent: Cloud"
        );

        Log.printLine(
                "Cloud and Fog devices created successfully."
        );


        // =====================================================
        // STEP 6: CREATE APPLICATION MODULES
        // =====================================================

        application =
                Application.createApplication(
                        "SensorApplication",
                        1
                );


        application.addAppModule(
                "sensor_processor",
                512,
                500,
                1000
        );


        application.addAppModule(
                "sensor_monitor",
                512,
                500,
                1000
        );


        Log.printLine(
                "Application created: SensorApplication"
        );

        Log.printLine(
                "Application module created: sensor_processor"
        );

        Log.printLine(
                "Application module created: sensor_monitor"
        );

        Log.printLine(
                "Application modules created successfully."
        );


        // =====================================================
        // STEP 7 & 8:
        // CREATE THREE SENSORS
        // =====================================================

        int userId = 1;

        String appId =
                application.getAppId();


        // FAST SENSOR
        Sensor fastSensor =
                new Sensor(
                        "fast_sensor",
                        "FAST_DATA",
                        userId,
                        appId,
                        new DeterministicDistribution(2)
                );


        // MEDIUM SENSOR
        Sensor mediumSensor =
                new Sensor(
                        "medium_sensor",
                        "MEDIUM_DATA",
                        userId,
                        appId,
                        new DeterministicDistribution(5)
                );


        // SLOW SENSOR
        Sensor slowSensor =
                new Sensor(
                        "slow_sensor",
                        "SLOW_DATA",
                        userId,
                        appId,
                        new DeterministicDistribution(10)
                );


        // Connect sensors to Fog node
        fastSensor.setGatewayDeviceId(
                fogNode.getId()
        );

        mediumSensor.setGatewayDeviceId(
                fogNode.getId()
        );

        slowSensor.setGatewayDeviceId(
                fogNode.getId()
        );


        // Sensor latency
        fastSensor.setLatency(1.0);
        mediumSensor.setLatency(1.0);
        slowSensor.setLatency(1.0);


        sensors.add(fastSensor);
        sensors.add(mediumSensor);
        sensors.add(slowSensor);


        Log.printLine(
                "Three sensors created successfully."
        );

        Log.printLine(
                "Fast Sensor : FAST_DATA -> every 2 time units"
        );

        Log.printLine(
                "Medium Sensor : MEDIUM_DATA -> every 5 time units"
        );

        Log.printLine(
                "Slow Sensor : SLOW_DATA -> every 10 time units"
        );


        // =====================================================
        // STEP 9:
        // CREATE APPLICATION EDGES
        // =====================================================

        /*
         * IMPORTANT:
         *
         * The SOURCE must be the tuple type:
         *
         * FAST_DATA
         * MEDIUM_DATA
         * SLOW_DATA
         *
         * NOT:
         *
         * fast_sensor
         * medium_sensor
         * slow_sensor
         *
         * Sensor.transmit() searches for an edge whose
         * source matches getTupleType().
         */


        // FAST_DATA -> sensor_processor
        application.addAppEdge(
                "FAST_DATA",
                "sensor_processor",
                1000,
                500,
                "FAST_DATA",
                Tuple.UP,
                AppEdge.SENSOR
        );


        // MEDIUM_DATA -> sensor_processor
        application.addAppEdge(
                "MEDIUM_DATA",
                "sensor_processor",
                1000,
                500,
                "MEDIUM_DATA",
                Tuple.UP,
                AppEdge.SENSOR
        );


        // SLOW_DATA -> sensor_processor
        application.addAppEdge(
                "SLOW_DATA",
                "sensor_processor",
                1000,
                500,
                "SLOW_DATA",
                Tuple.UP,
                AppEdge.SENSOR
        );


        // sensor_processor -> sensor_monitor
        application.addAppEdge(
                "sensor_processor",
                "sensor_monitor",
                500,
                100,
                "PROCESSED_DATA",
                Tuple.UP,
                AppEdge.MODULE
        );


        Log.printLine(
                "Application edges created successfully."
        );

        Log.printLine(
                "FAST_DATA -> sensor_processor"
        );

        Log.printLine(
                "MEDIUM_DATA -> sensor_processor"
        );

        Log.printLine(
                "SLOW_DATA -> sensor_processor"
        );

        Log.printLine(
                "sensor_processor -> sensor_monitor"
        );


        // =====================================================
        // TUPLE MAPPINGS
        // =====================================================

        application.addTupleMapping(
                "sensor_processor",
                "FAST_DATA",
                "PROCESSED_DATA",
                new FractionalSelectivity(1.0)
        );


        application.addTupleMapping(
                "sensor_processor",
                "MEDIUM_DATA",
                "PROCESSED_DATA",
                new FractionalSelectivity(1.0)
        );


        application.addTupleMapping(
                "sensor_processor",
                "SLOW_DATA",
                "PROCESSED_DATA",
                new FractionalSelectivity(1.0)
        );


        Log.printLine(
                "Tuple mappings configured successfully."
        );

        Log.printLine(
                "FAST_DATA -> PROCESSED_DATA"
        );

        Log.printLine(
                "MEDIUM_DATA -> PROCESSED_DATA"
        );

        Log.printLine(
                "SLOW_DATA -> PROCESSED_DATA"
        );


        // =====================================================
        // APPLICATION LOOP
        // =====================================================

        final AppLoop loop =
                new AppLoop(
                        new ArrayList<String>() {{
                            add("sensor_processor");
                            add("sensor_monitor");
                        }}
                );


        List<AppLoop> loops =
                new ArrayList<AppLoop>();

        loops.add(loop);

        application.setLoops(loops);


        Log.printLine(
                "Application loop configured successfully."
        );


        // =====================================================
        // STEP 10:
        // MODULE PLACEMENT
        // =====================================================

        ModuleMapping moduleMapping =
                ModuleMapping.createModuleMapping();


        moduleMapping.addModuleToDevice(
                "sensor_processor",
                fogNode.getName()
        );


        moduleMapping.addModuleToDevice(
                "sensor_monitor",
                cloud.getName()
        );


        Log.printLine(
                "Module placement configured successfully."
        );

        Log.printLine(
                "sensor_processor -> Fog Node"
        );

        Log.printLine(
                "sensor_monitor -> Cloud"
        );


        // =====================================================
        // STEP 12:
        // CREATE CONTROLLER
        // =====================================================

        Controller controller =
                new Controller(
                        "master-controller",
                        fogDevices,
                        sensors,
                        new ArrayList<>()
                );


        ModulePlacementMapping modulePlacement =
                new ModulePlacementMapping(
                        fogDevices,
                        application,
                        moduleMapping
                );


        controller.submitApplication(
                application,
                modulePlacement
        );


        Log.printLine(
                "Application submitted to controller."
        );


        // =====================================================
        // STEP 13:
        // START SIMULATION
        // =====================================================

        Log.printLine(
                "------------------------------------------"
        );

        Log.printLine(
                "Starting iFogSim2 simulation..."
        );

        Log.printLine(
                "------------------------------------------"
        );


        TimeKeeper.getInstance()
                .setSimulationStartTime(
                        Calendar.getInstance()
                                .getTimeInMillis()
                );


        CloudSim.startSimulation();


        CloudSim.stopSimulation();


        Log.printLine(
                "------------------------------------------"
        );

        Log.printLine(
                "Simulation completed."
        );

        Log.printLine(
                "------------------------------------------"
        );
    }


    // =========================================================
    // CREATE FOG DEVICE
    // =========================================================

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


        // Processing element
        List<Pe> peList =
                new ArrayList<Pe>();


        peList.add(
                new Pe(
                        0,
                        new PeProvisionerOverbooking(mips)
                )
        );


        // Host
        int hostId =
                FogUtils.generateEntityId();


        PowerHost host =
                new PowerHost(
                        hostId,
                        new RamProvisionerSimple(ram),
                        new BwProvisionerOverbooking(10000),
                        1000000,
                        peList,
                        new StreamOperatorScheduler(
                                peList
                        ),
                        new FogLinearPowerModel(
                                busyPower,
                                idlePower
                        )
                );


        List<Host> hostList =
                new ArrayList<Host>();

        hostList.add(host);


        // Device characteristics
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
                            nodeName,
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