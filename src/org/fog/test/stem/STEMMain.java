
package org.fog.test.stem;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import org.cloudbus.cloudsim.Log;
import org.cloudbus.cloudsim.core.CloudSim;

import org.fog.entities.Actuator;
import org.fog.entities.FogBroker;
import org.fog.entities.FogDevice;
import org.fog.entities.Sensor;

import org.fog.placement.Controller;
import org.fog.placement.ModuleMapping;
import org.fog.placement.ModulePlacementEdgewards;

import org.fog.test.stem.topology.FogTopology;
import org.fog.utils.TimeKeeper;

public class STEMMain {

    public static void main(String[] args) {

        try {

            System.out.println("======================================");
            System.out.println("       STEM SIMULATION STARTED        ");
            System.out.println("======================================");

            // STEP 1: Initialize CloudSim
            int numUsers = 1;

            Calendar calendar = Calendar.getInstance();

            boolean traceFlag = false;

            Log.disable();

            CloudSim.init(
                    numUsers,
                    calendar,
                    traceFlag
            );

            System.out.println("CloudSim initialized.");

            // STEP 2: Create broker
            FogBroker broker =
                    new FogBroker("stem-broker");

            System.out.println(
                    "Broker created: " + broker.getId()
            );

            // STEP 3: Create fog topology
            List<FogDevice> fogDevices =
                    FogTopology.createFogDevices();

            System.out.println(
                    "Fog devices created: " + fogDevices.size()
            );

            // STEP 4: Create simulated sensors
            List<Sensor> sensors =
                    FogTopology.createSensors(broker.getId());

            System.out.println(
                    "Sensors created: " + sensors.size()
            );

            // STEP 5: Create actuator list
            // No physical actuators are required.
            List<Actuator> actuators =
                    new ArrayList<Actuator>();

            // STEP 6: Create STEM application
            org.fog.application.Application application =
                    STEMApplication.createApplication(
                            broker.getId()
                    );

            application.setUserId(broker.getId());

            System.out.println(
                    "STEM application created: "
                    + STEMApplication.APP_ID
            );

            // STEP 7: Create module mapping
            ModuleMapping moduleMapping =
                    ModuleMapping.createModuleMapping();

            // STEP 8: Create controller
            Controller controller =
                    new Controller(
                            "stem-controller",
                            fogDevices,
                            sensors,
                            actuators
                    );

            System.out.println("Controller created.");

            // STEP 9: Submit application
            controller.submitApplication(
                    application,
                    0,
                    new ModulePlacementEdgewards(
                            fogDevices,
                            sensors,
                            actuators,
                            application,
                            moduleMapping
                    )
            );

            System.out.println(
                    "STEM application submitted successfully."
            );

            // STEP 10: Start simulation
            TimeKeeper.getInstance().setSimulationStartTime(
                    Calendar.getInstance().getTimeInMillis()
            );

            System.out.println("--------------------------------------");
            System.out.println("STARTING iFogSim2 SIMULATION");
            System.out.println("--------------------------------------");

            CloudSim.startSimulation();

            CloudSim.stopSimulation();

            System.out.println("--------------------------------------");
            System.out.println("STEM SIMULATION FINISHED");
            System.out.println("--------------------------------------");

            System.out.println(
                    "Fog devices: " + fogDevices.size()
            );

            System.out.println(
                    "Sensors: " + sensors.size()
            );

            System.out.println(
                    "Application: " + STEMApplication.APP_ID
            );

            System.out.println("Simulation completed successfully.");

        } catch (Exception e) {

            System.err.println(
                    "STEM SIMULATION FAILED!"
            );

            e.printStackTrace();
        }
    }
}
