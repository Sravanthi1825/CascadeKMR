
package org.fog.test.stem;

import java.util.ArrayList;
import java.util.List;

import org.fog.application.Application;
import org.fog.application.AppEdge;
import org.fog.application.AppLoop;
import org.fog.application.selectivity.FractionalSelectivity;
import org.fog.entities.Tuple;

public class STEMApplication {

    public static final String APP_ID = "STEM_APP";

    public static Application createApplication(int userId) {

        Application application =
                Application.createApplication(APP_ID, userId);

        // 1. Create application modules
        application.addAppModule("sensor_ingestion", 10);
        application.addAppModule("security_analyzer", 10);
        application.addAppModule("sensor_fusion", 10);
        application.addAppModule("tinyml_classifier", 10);
        application.addAppModule("adaptive_scheduler", 10);

        // 2. Sensor input edges
        addSensorEdge(application, "TEMPERATURE");
        addSensorEdge(application, "HUMIDITY");
        addSensorEdge(application, "PRESSURE");
        addSensorEdge(application, "VIBRATION");
        addSensorEdge(application, "EMI_INDICATOR");

        // 3. Module communication edges
        application.addAppEdge(
                "sensor_ingestion",
                "security_analyzer",
                1000, 500,
                "RAW_SENSOR_DATA",
                Tuple.UP,
                AppEdge.MODULE);

        application.addAppEdge(
                "security_analyzer",
                "sensor_fusion",
                1000, 500,
                "SECURITY_FEATURES",
                Tuple.UP,
                AppEdge.MODULE);

        application.addAppEdge(
                "sensor_fusion",
                "tinyml_classifier",
                1500, 500,
                "FUSED_FEATURES",
                Tuple.UP,
                AppEdge.MODULE);

        application.addAppEdge(
                "tinyml_classifier",
                "adaptive_scheduler",
                1000, 500,
                "CLASSIFICATION_RESULT",
                Tuple.UP,
                AppEdge.MODULE);

        // 4. Define tuple mappings
        addSensorMapping(application, "TEMPERATURE");
        addSensorMapping(application, "HUMIDITY");
        addSensorMapping(application, "PRESSURE");
        addSensorMapping(application, "VIBRATION");
        addSensorMapping(application, "EMI_INDICATOR");

        application.addTupleMapping(
                "security_analyzer",
                "RAW_SENSOR_DATA",
                "SECURITY_FEATURES",
                new FractionalSelectivity(1.0));

        application.addTupleMapping(
                "sensor_fusion",
                "SECURITY_FEATURES",
                "FUSED_FEATURES",
                new FractionalSelectivity(1.0));

        application.addTupleMapping(
                "tinyml_classifier",
                "FUSED_FEATURES",
                "CLASSIFICATION_RESULT",
                new FractionalSelectivity(1.0));

        // 5. Define application execution loop
        List<String> loopModules = new ArrayList<>();

        loopModules.add("sensor_ingestion");
        loopModules.add("security_analyzer");
        loopModules.add("sensor_fusion");
        loopModules.add("tinyml_classifier");
        loopModules.add("adaptive_scheduler");

        AppLoop loop = new AppLoop(loopModules);

        List<AppLoop> loops = new ArrayList<>();
        loops.add(loop);

        application.setLoops(loops);

        return application;
    }

    private static void addSensorEdge(
            Application application,
            String sensorType) {

        application.addAppEdge(
                sensorType,
                "sensor_ingestion",
                1000, 500,
                sensorType,
                Tuple.UP,
                AppEdge.SENSOR);
    }

    private static void addSensorMapping(
            Application application,
            String sensorType) {

        application.addTupleMapping(
                "sensor_ingestion",
                sensorType,
                "RAW_SENSOR_DATA",
                new FractionalSelectivity(1.0));
    }
}
