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


/**
 * ============================================================
 * EXPERIMENT 2
 * ============================================================
 *
 * Title:
 * Create Fog nodes with heterogeneous configurations
 * and create different application models.
 *
 * Simulator : iFogSim2
 * Language  : Java
 * IDE       : Eclipse
 *
 * Class : LabAssignment2
 *
 * ============================================================
 */
public class LabAssignment2 {

    // ============================================================
    // GLOBAL LISTS
    // ============================================================

    static List<FogDevice> fogDevices =
            new ArrayList<FogDevice>();

    static List<Sensor> sensors =
            new ArrayList<Sensor>();

    static List<Actuator> actuators =
            new ArrayList<Actuator>();


    // ============================================================
    // MAIN METHOD
    // ============================================================

    public static void main(String[] args) {

        Log.printLine("");
        Log.printLine("==========================================");
        Log.printLine("        iFogSim2 - EXPERIMENT 2");
        Log.printLine("==========================================");


        try {

            // ====================================================
            // STEP 1: INITIALIZE CLOUDSIM
            // ====================================================

            Log.printLine("");
            Log.printLine("STEP 1: INITIALIZING CLOUDSIM");
            Log.printLine("------------------------------------------");

            int numUsers = 1;

            Calendar calendar =
                    Calendar.getInstance();

            boolean traceFlag = false;

            CloudSim.init(
                    numUsers,
                    calendar,
                    traceFlag
            );

            Log.printLine(
                    "CloudSim initialized successfully."
            );


            // ====================================================
            // STEP 2: CREATE BROKER
            // ====================================================

            Log.printLine("");
            Log.printLine("STEP 2: CREATING FOG BROKER");
            Log.printLine("------------------------------------------");

            FogBroker broker =
                    new FogBroker("broker");

            int brokerId =
                    broker.getId();

            Log.printLine(
                    "Fog Broker created successfully."
            );

            Log.printLine(
                    "Broker ID : " + brokerId
            );


            // ====================================================
            // STEP 3: CREATE CLOUD AND HETEROGENEOUS
            //         FOG DEVICES
            // ====================================================

            Log.printLine("");
            Log.printLine(
                    "STEP 3: CREATING CLOUD AND FOG DEVICES"
            );

            Log.printLine(
                    "------------------------------------------"
            );


            // ----------------------------------------------------
            // CLOUD
            // ----------------------------------------------------

            FogDevice cloud =
                    createFogDevice(
                            "cloud",
                            10000,
                            16384,
                            10000,
                            10000,
                            0,
                            0.01,
                            16 * 103,
                            16 * 83.25
                    );

            cloud.setParentId(-1);

            fogDevices.add(cloud);


            // ----------------------------------------------------
            // FOG NODE 1
            // 4000 MIPS / 8192 MB
            // ----------------------------------------------------

            FogDevice fogNode1 =
                    createFogDevice(
                            "fog_node_1",
                            4000,
                            8192,
                            5000,
                            5000,
                            1,
                            0.01,
                            107.339,
                            83.4333
                    );

            fogNode1.setParentId(
                    cloud.getId()
            );

            fogNode1.setUplinkLatency(10);

            fogDevices.add(fogNode1);


            // ----------------------------------------------------
            // FOG NODE 2
            // 2500 MIPS / 4096 MB
            // ----------------------------------------------------

            FogDevice fogNode2 =
                    createFogDevice(
                            "fog_node_2",
                            2500,
                            4096,
                            4000,
                            4000,
                            2,
                            0.01,
                            107.339,
                            83.4333
                    );

            fogNode2.setParentId(
                    fogNode1.getId()
            );

            fogNode2.setUplinkLatency(5);

            fogDevices.add(fogNode2);


            // ----------------------------------------------------
            // FOG NODE 3
            // 1000 MIPS / 2048 MB
            // ----------------------------------------------------

            FogDevice fogNode3 =
                    createFogDevice(
                            "fog_node_3",
                            1000,
                            2048,
                            3000,
                            3000,
                            2,
                            0.01,
                            107.339,
                            83.4333
                    );

            fogNode3.setParentId(
                    fogNode1.getId()
            );

            fogNode3.setUplinkLatency(5);

            fogDevices.add(fogNode3);


            // ====================================================
            // DISPLAY DEVICE CONFIGURATION
            // ====================================================

            Log.printLine(
                    "Cloud and Fog devices created successfully."
            );

            Log.printLine(
                    "cloud : 10000 MIPS, 16384 MB RAM"
            );

            Log.printLine(
                    "fog_node_1 : 4000 MIPS, 8192 MB RAM"
            );

            Log.printLine(
                    "fog_node_2 : 2500 MIPS, 4096 MB RAM"
            );

            Log.printLine(
                    "fog_node_3 : 1000 MIPS, 2048 MB RAM"
            );


            // ====================================================
            // STEP 4: CREATE APPLICATIONS
            // ====================================================

            Log.printLine("");
            Log.printLine(
                    "STEP 4: CREATING APPLICATION MODELS"
            );

            Log.printLine(
                    "------------------------------------------"
            );


            Application videoApplication =
                    createVideoApplication(
                            "Video_Monitoring_Application",
                            brokerId
                    );


            Application temperatureApplication =
                    createTemperatureApplication(
                            "Temperature_Monitoring_Application",
                            brokerId
                    );


            Log.printLine(
                    "Video Monitoring Application created."
            );

            Log.printLine(
                    "Temperature Monitoring Application created."
            );

            Log.printLine(
                    "Two application models created successfully."
            );


            // ====================================================
            // STEP 5: CREATE SENSORS
            // ====================================================

            Log.printLine("");
            Log.printLine(
                    "STEP 5: CREATING SENSORS"
            );

            Log.printLine(
                    "------------------------------------------"
            );


            // ----------------------------------------------------
            // CAMERA SENSOR
            // ----------------------------------------------------

            Sensor cameraSensor =
                    new Sensor(
                            "camera_sensor",
                            "CAMERA",
                            brokerId,
                            videoApplication.getAppId(),
                            new DeterministicDistribution(5)
                    );

            cameraSensor.setGatewayDeviceId(
                    fogNode2.getId()
            );

            cameraSensor.setLatency(1.0);

            sensors.add(cameraSensor);


            // ----------------------------------------------------
            // TEMPERATURE SENSOR
            // ----------------------------------------------------

            Sensor temperatureSensor =
                    new Sensor(
                            "temperature_sensor",
                            "TEMPERATURE",
                            brokerId,
                            temperatureApplication.getAppId(),
                            new DeterministicDistribution(5)
                    );

            temperatureSensor.setGatewayDeviceId(
                    fogNode3.getId()
            );

            temperatureSensor.setLatency(1.0);

            sensors.add(temperatureSensor);


            Log.printLine(
                    "Camera sensor created."
            );

            Log.printLine(
                    "Temperature sensor created."
            );

            Log.printLine(
                    "Sensors connected to Fog nodes."
            );


            // ====================================================
            // STEP 6: CONFIGURE MODULE PLACEMENT
            // ====================================================

            Log.printLine("");
            Log.printLine(
                    "STEP 6: CONFIGURING MODULE PLACEMENT"
            );

            Log.printLine(
                    "------------------------------------------"
            );


            /*
             * Video application:
             *
             * video_detector  -> fog_node_2
             * video_analyzer  -> fog_node_1
             * video_monitor   -> cloud
             *
             * Temperature application:
             *
             * temperature_processor -> fog_node_3
             * temperature_monitor   -> cloud
             */


            ModuleMapping videoMapping =
                    ModuleMapping.createModuleMapping();


            videoMapping.addModuleToDevice(
                    "video_detector",
                    "fog_node_2"
            );

            videoMapping.addModuleToDevice(
                    "video_analyzer",
                    "fog_node_1"
            );

            videoMapping.addModuleToDevice(
                    "video_monitor",
                    "cloud"
            );


            ModuleMapping temperatureMapping =
                    ModuleMapping.createModuleMapping();


            temperatureMapping.addModuleToDevice(
                    "temperature_processor",
                    "fog_node_3"
            );

            temperatureMapping.addModuleToDevice(
                    "temperature_monitor",
                    "cloud"
            );


            Log.printLine(
                    "video_detector -> fog_node_2"
            );

            Log.printLine(
                    "video_analyzer -> fog_node_1"
            );

            Log.printLine(
                    "video_monitor -> cloud"
            );

            Log.printLine(
                    "temperature_processor -> fog_node_3"
            );

            Log.printLine(
                    "temperature_monitor -> cloud"
            );


            // ====================================================
            // STEP 7: CREATE CONTROLLER
            // ====================================================

            Log.printLine("");
            Log.printLine(
                    "STEP 7: CREATING CONTROLLER"
            );

            Log.printLine(
                    "------------------------------------------"
            );


            Controller controller =
                    new Controller(
                            "master-controller",
                            fogDevices,
                            sensors,
                            actuators
                    );


            // ====================================================
            // STEP 8: SUBMIT APPLICATIONS
            // ====================================================

            Log.printLine("");
            Log.printLine(
                    "STEP 8: SUBMITTING APPLICATIONS"
            );

            Log.printLine(
                    "------------------------------------------"
            );


            controller.submitApplication(
                    videoApplication,
                    new ModulePlacementMapping(
                            fogDevices,
                            videoApplication,
                            videoMapping
                    )
            );


            controller.submitApplication(
                    temperatureApplication,
                    new ModulePlacementMapping(
                            fogDevices,
                            temperatureApplication,
                            temperatureMapping
                    )
            );


            Log.printLine(
                    "Video application submitted."
            );

            Log.printLine(
                    "Temperature application submitted."
            );


            // ====================================================
            // STEP 9: DISPLAY EXPERIMENT CONFIGURATION
            // ====================================================

            Log.printLine("");
            Log.printLine(
                    "STEP 9: EXPERIMENT CONFIGURATION"
            );

            Log.printLine(
                    "------------------------------------------"
            );

            Log.printLine(
                    "Number of Cloud nodes : 1"
            );

            Log.printLine(
                    "Number of Fog nodes   : 3"
            );

            Log.printLine(
                    "Number of applications: 2"
            );

            Log.printLine(
                    "Number of sensors     : 2"
            );


            Log.printLine("");
            Log.printLine(
                    "Video workflow:"
            );

            Log.printLine(
                    "Camera Sensor -> video_detector"
            );

            Log.printLine(
                    "video_detector -> video_analyzer"
            );

            Log.printLine(
                    "video_analyzer -> video_monitor"
            );

            Log.printLine(
                    "video_monitor -> Cloud"
            );


            Log.printLine("");
            Log.printLine(
                    "Temperature workflow:"
            );

            Log.printLine(
                    "Temperature Sensor -> temperature_processor"
            );

            Log.printLine(
                    "temperature_processor -> temperature_monitor"
            );

            Log.printLine(
                    "temperature_monitor -> Cloud"
            );


            // ====================================================
            // STEP 10: START SIMULATION
            // ====================================================

            Log.printLine("");
            Log.printLine(
                    "STEP 10: STARTING CLOUDSIM SIMULATION"
            );

            Log.printLine(
                    "------------------------------------------"
            );


            TimeKeeper.getInstance()
                    .setSimulationStartTime(
                            Calendar.getInstance()
                                    .getTimeInMillis()
                    );


            long realStartTime =
                    System.currentTimeMillis();


            Log.printLine(
                    "CloudSim simulation started..."
            );


            CloudSim.startSimulation();


            CloudSim.stopSimulation();


            long realEndTime =
                    System.currentTimeMillis();


            long realExecutionTime =
                    realEndTime - realStartTime;


            Log.printLine("");
            Log.printLine(
                    "CloudSim simulation completed."
            );

            Log.printLine(
                    "Real execution time : "
                    + realExecutionTime
                    + " ms"
            );


            // ====================================================
            // STEP 11: DISPLAY PERFORMANCE RESULTS
            // ====================================================

            Log.printLine("");
            Log.printLine(
                    "STEP 11: PERFORMANCE RESULTS"
            );

            Log.printLine(
                    "------------------------------------------"
            );


            /*
             * The iFogSim Controller reports:
             *
             * 1. Execution time
             * 2. Application loop delays
             * 3. Tuple CPU execution delays
             * 4. Energy consumption
             * 5. Cloud execution cost
             * 6. Network usage
             *
             * These values are generated by the simulation.
             */


            Log.printLine("");
            Log.printLine(
                    "Experiment 2 simulation finished."
            );

            Log.printLine(
                    "Performance statistics were generated "
                    + "by the iFogSim Controller."
            );


            Log.printLine("");
            Log.printLine(
                    "=========================================="
            );

            Log.printLine(
                    "       EXPERIMENT 2 COMPLETED"
            );

            Log.printLine(
                    "=========================================="
            );


        } catch (Exception e) {

            Log.printLine("");
            Log.printLine(
                    "ERROR OCCURRED DURING EXPERIMENT 2"
            );

            e.printStackTrace();
        }
    }


    // ============================================================
    // CREATE VIDEO MONITORING APPLICATION
    // ============================================================

    private static Application createVideoApplication(
            String appId,
            int userId) {


        Application application =
                Application.createApplication(
                        appId,
                        userId
                );


        // --------------------------------------------------------
        // APPLICATION MODULES
        // --------------------------------------------------------

        application.addAppModule(
                "video_detector",
                10,
                1000,
                1000
        );

        application.addAppModule(
                "video_analyzer",
                10,
                1000,
                1000
        );

        application.addAppModule(
                "video_monitor",
                10,
                1000,
                1000
        );


        // --------------------------------------------------------
        // APPLICATION EDGES
        // --------------------------------------------------------

        application.addAppEdge(
                "CAMERA",
                "video_detector",
                1000,
                2000,
                "CAMERA_DATA",
                Tuple.UP,
                AppEdge.SENSOR
        );


        application.addAppEdge(
                "video_detector",
                "video_analyzer",
                2000,
                2000,
                "VIDEO_DETECTED",
                Tuple.UP,
                AppEdge.MODULE
        );


        application.addAppEdge(
                "video_analyzer",
                "video_monitor",
                1000,
                1000,
                "VIDEO_ANALYSIS",
                Tuple.UP,
                AppEdge.MODULE
        );


        application.addAppEdge(
                "video_monitor",
                "cloud",
                500,
                500,
                "VIDEO_RESULT",
                Tuple.UP,
                AppEdge.MODULE
        );


        // --------------------------------------------------------
        // TUPLE MAPPINGS
        // --------------------------------------------------------

        application.addTupleMapping(
                "video_detector",
                "CAMERA_DATA",
                "VIDEO_DETECTED",
                new FractionalSelectivity(1.0)
        );


        application.addTupleMapping(
                "video_analyzer",
                "VIDEO_DETECTED",
                "VIDEO_ANALYSIS",
                new FractionalSelectivity(1.0)
        );


        application.addTupleMapping(
                "video_monitor",
                "VIDEO_ANALYSIS",
                "VIDEO_RESULT",
                new FractionalSelectivity(1.0)
        );


        // --------------------------------------------------------
        // APPLICATION LOOP
        // --------------------------------------------------------

        List<String> videoLoopModules =
                new ArrayList<String>();

        videoLoopModules.add(
                "video_detector"
        );

        videoLoopModules.add(
                "video_analyzer"
        );

        videoLoopModules.add(
                "video_monitor"
        );


        AppLoop videoLoop =
                new AppLoop(
                        videoLoopModules
                );


        List<AppLoop> videoLoops =
                new ArrayList<AppLoop>();

        videoLoops.add(videoLoop);

        application.setLoops(videoLoops);


        return application;
    }


    // ============================================================
    // CREATE TEMPERATURE MONITORING APPLICATION
    // ============================================================

    private static Application createTemperatureApplication(
            String appId,
            int userId) {


        Application application =
                Application.createApplication(
                        appId,
                        userId
                );


        // --------------------------------------------------------
        // APPLICATION MODULES
        // --------------------------------------------------------

        application.addAppModule(
                "temperature_processor",
                10,
                1000,
                1000
        );

        application.addAppModule(
                "temperature_monitor",
                10,
                1000,
                1000
        );


        // --------------------------------------------------------
        // APPLICATION EDGES
        // --------------------------------------------------------

        application.addAppEdge(
                "TEMPERATURE",
                "temperature_processor",
                500,
                1000,
                "TEMPERATURE_DATA",
                Tuple.UP,
                AppEdge.SENSOR
        );


        application.addAppEdge(
                "temperature_processor",
                "temperature_monitor",
                1000,
                1000,
                "TEMPERATURE_PROCESSED",
                Tuple.UP,
                AppEdge.MODULE
        );


        application.addAppEdge(
                "temperature_monitor",
                "cloud",
                500,
                500,
                "TEMPERATURE_RESULT",
                Tuple.UP,
                AppEdge.MODULE
        );


        // --------------------------------------------------------
        // TUPLE MAPPINGS
        // --------------------------------------------------------

        application.addTupleMapping(
                "temperature_processor",
                "TEMPERATURE_DATA",
                "TEMPERATURE_PROCESSED",
                new FractionalSelectivity(1.0)
        );


        application.addTupleMapping(
                "temperature_monitor",
                "TEMPERATURE_PROCESSED",
                "TEMPERATURE_RESULT",
                new FractionalSelectivity(1.0)
        );


        // --------------------------------------------------------
        // APPLICATION LOOP
        // --------------------------------------------------------

        List<String> temperatureLoopModules =
                new ArrayList<String>();

        temperatureLoopModules.add(
                "temperature_processor"
        );

        temperatureLoopModules.add(
                "temperature_monitor"
        );


        AppLoop temperatureLoop =
                new AppLoop(
                        temperatureLoopModules
                );


        List<AppLoop> temperatureLoops =
                new ArrayList<AppLoop>();

        temperatureLoops.add(
                temperatureLoop
        );

        application.setLoops(
                temperatureLoops
        );


        return application;
    }


    // ============================================================
    // CREATE FOG DEVICE
    // ============================================================

    private static FogDevice createFogDevice(
            String deviceName,
            long mips,
            int ram,
            long uplinkBandwidth,
            long downlinkBandwidth,
            int level,
            double ratePerMips,
            double busyPower,
            double idlePower) {


        // --------------------------------------------------------
        // CREATE PE
        // --------------------------------------------------------

        List<Pe> peList =
                new ArrayList<Pe>();


        peList.add(
                new Pe(
                        0,
                        new PeProvisionerSimple(
                                mips
                        )
                )
        );


        // --------------------------------------------------------
        // CREATE HOST
        // --------------------------------------------------------

        int hostId =
                FogUtils.generateEntityId();


        long storage =
                1000000;


        int hostBandwidth =
                10000;


        PowerHost host =
                new PowerHost(
                        hostId,
                        new RamProvisionerSimple(
                                ram
                        ),
                        new BwProvisionerSimple(
                                hostBandwidth
                        ),
                        storage,
                        peList,
                        new StreamOperatorScheduler(
                                peList
                        ),
                        new FogLinearPowerModel(
                                busyPower,
                                idlePower
                        )
                );


        // --------------------------------------------------------
        // HOST LIST
        // --------------------------------------------------------

        List<Host> hostList =
                new ArrayList<Host>();

        hostList.add(host);


        // --------------------------------------------------------
        // FOG DEVICE CHARACTERISTICS
        // --------------------------------------------------------

        String architecture =
                "x86";

        String operatingSystem =
                "Linux";

        String virtualMachineManager =
                "Xen";


        double timeZone =
                10.0;

        double cost =
                3.0;

        double costPerMemory =
                0.05;

        double costPerStorage =
                0.001;

        double costPerBandwidth =
                0.0;


        List<Storage> storageList =
                new ArrayList<Storage>();


        FogDeviceCharacteristics characteristics =
                new FogDeviceCharacteristics(
                        architecture,
                        operatingSystem,
                        virtualMachineManager,
                        host,
                        timeZone,
                        cost,
                        costPerMemory,
                        costPerStorage,
                        costPerBandwidth
                );


        // --------------------------------------------------------
        // CREATE FOG DEVICE
        // --------------------------------------------------------

        FogDevice fogDevice = null;


        try {

            fogDevice =
                    new FogDevice(
                            deviceName,
                            characteristics,
                            new AppModuleAllocationPolicy(
                                    hostList
                            ),
                            storageList,
                            10,
                            uplinkBandwidth,
                            downlinkBandwidth,
                            0,
                            ratePerMips
                    );


        } catch (Exception e) {

            e.printStackTrace();
        }


        // --------------------------------------------------------
        // SET LEVEL
        // --------------------------------------------------------

        if (fogDevice != null) {

            fogDevice.setLevel(level);
        }


        return fogDevice;
    }
}