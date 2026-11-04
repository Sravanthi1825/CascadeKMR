
package org.fog.test.stem;

import java.util.ArrayList;
import java.util.List;

import org.fog.test.stem.sensor.SensorDataGenerator;
import org.fog.test.stem.sensor.SensorDataGenerator.SensorReading;
import org.fog.test.stem.security.SecurityAnalyzer;
import org.fog.test.stem.security.SecurityAnalyzer.SecurityResult;
import org.fog.test.stem.fusion.SensorFusion;
import org.fog.test.stem.fusion.SensorFusion.FusionResult;
import org.fog.test.stem.ml.STEMDataset;
import org.fog.test.stem.ml.STEMClassifier;
import org.fog.test.stem.model.STEMFeature;

public class STEMProcessingPipeline {

    private static final int TOTAL_BATCHES = 50;

    private final SensorDataGenerator generator;
    private final SecurityAnalyzer securityAnalyzer;
    private final SensorFusion sensorFusion;
    private final STEMClassifier classifier;
    private final STEMOrchestration orchestration;

    private final STEMDataset datasetGenerator;

    private final List<String> sensorNames;
    private final List<String> sensorTypes;

    public STEMProcessingPipeline() {

        generator = new SensorDataGenerator();
        securityAnalyzer = new SecurityAnalyzer();
        sensorFusion = new SensorFusion();
        classifier = new STEMClassifier();
        orchestration = new STEMOrchestration();

        datasetGenerator = new STEMDataset();

        sensorNames = new ArrayList<>();
        sensorTypes = new ArrayList<>();

        initializeSensors();

        trainClassifier();
    }

    // Initialize five simulated sensors.
    private void initializeSensors() {

        sensorNames.add("temperature-1");
        sensorNames.add("humidity-1");
        sensorNames.add("pressure-1");
        sensorNames.add("vibration-1");
        sensorNames.add("emi-1");

        sensorTypes.add("temperature");
        sensorTypes.add("humidity");
        sensorTypes.add("pressure");
        sensorTypes.add("vibration");
        sensorTypes.add("emi");
    }

    // Train the TinyML classifier.
    private void trainClassifier() {

        System.out.println("\n========== STEM MODEL TRAINING ==========");

        STEMDataset.Dataset dataset =
                datasetGenerator.generateDataset(300);

        classifier.train(
                dataset.features,
                dataset.labels);

        System.out.println("Model training completed.");

        System.out.println(
                "Soft voting weight: " + classifier.getRho());
    }

    // Generate readings for all sensors.
    private List<SensorReading> generateReadings(int batchId) {

        List<SensorReading> readings = new ArrayList<>();

        for (int i = 0; i < sensorNames.size(); i++) {

            SensorReading reading =
                    generator.generateReading(
                            sensorNames.get(i),
                            sensorTypes.get(i),
                            batchId * 5.0,
                            batchId);

            readings.add(reading);
        }

        return readings;
    }

    // Analyze security for each sensor.
    private List<SecurityResult> analyzeSecurity(
            List<SensorReading> readings) {

        List<SecurityResult> results = new ArrayList<>();

        for (SensorReading reading : readings) {

            double standardDeviation =
                    getStandardDeviation(reading.sensorType);

            SecurityResult result =
                    securityAnalyzer.analyze(
                            reading,
                            standardDeviation);

            results.add(result);
        }

        return results;
    }

    // Sensor noise standard deviations.
    private double getStandardDeviation(String sensorType) {

        switch (sensorType.toLowerCase()) {

            case "temperature":
                return 0.2;

            case "humidity":
                return 0.5;

            case "pressure":
                return 0.3;

            case "vibration":
                return 0.02;

            case "emi":
            case "emi_indicator":
                return 0.005;

            default:
                return 0.1;
        }
    }

    // Perform reliability-weighted sensor fusion.
    private FusionResult performFusion(
            List<SensorReading> readings,
            List<SecurityResult> securityResults) {

        return sensorFusion.fuse(
                readings,
                securityResults);
    }

    // Perform TinyML classification.
    private int classify(
            FusionResult fusionResult,
            List<SecurityResult> securityResults) {

        STEMFeature feature =
                new STEMFeature(
                        fusionResult,
                        securityResults);

        double[] probabilities =
                classifier.predictProbabilities(
                        feature.featureVector);

        int prediction =
                classifier.predict(
                        feature.featureVector);

        System.out.println("\n========== TINYML CLASSIFICATION ==========");

        System.out.println(
                "Predicted class: "
                + classifier.getClassName(prediction));

        System.out.println(
                "Normal probability: "
                + String.format("%.4f", probabilities[0]));

        System.out.println(
                "Suspicious probability: "
                + String.format("%.4f", probabilities[1]));

        System.out.println(
                "Critical probability: "
                + String.format("%.4f", probabilities[2]));

        return prediction;
    }

    // Connect security analysis to adaptive scheduling.
    private void executeOrchestration(
            int batchId,
            List<SecurityResult> securityResults) {

        double[] risks = new double[securityResults.size()];

        for (int i = 0; i < securityResults.size(); i++) {

            risks[i] =
                    securityResults.get(i).securityRiskScore;
        }

        orchestration.executeBatch(
                batchId,
                risks);
    }

    // Process one complete sensor batch.
    public void processReadingBatch(int batchId) {

        System.out.println("\n\n########################################");
        System.out.println("PROCESSING SENSOR BATCH: " + batchId);
        System.out.println("########################################");

        // STEP 1: Generate sensor readings.
        List<SensorReading> readings =
                generateReadings(batchId);

        System.out.println("\n========== SENSOR READINGS ==========");

        for (SensorReading reading : readings) {

            System.out.println(
                    reading.sensorName
                    + " | Type: " + reading.sensorType
                    + " | Observed: "
                    + String.format("%.4f", reading.observedValue));
        }

        // STEP 2: Security analysis.
        List<SecurityResult> securityResults =
                analyzeSecurity(readings);

        System.out.println("\n========== SECURITY ANALYSIS ==========");

        for (int i = 0; i < securityResults.size(); i++) {

            SecurityResult result = securityResults.get(i);

            double reliability =
                    1.0 - result.securityRiskScore;

            System.out.println(
                    readings.get(i).sensorName
                    + " | Risk: "
                    + String.format("%.4f", result.securityRiskScore)
                    + " | Reliability: "
                    + String.format("%.4f", reliability));
        }

        // STEP 3: Sensor fusion.
        FusionResult fusionResult =
                performFusion(
                        readings,
                        securityResults);

        System.out.println("\n========== SENSOR FUSION ==========");

        System.out.println(
                "Fused value: "
                + String.format("%.4f", fusionResult.fusedValue));

        System.out.println(
                "Total reliability: "
                + String.format("%.4f", fusionResult.totalReliability));

        // STEP 4: TinyML classification.
        int prediction =
                classify(
                        fusionResult,
                        securityResults);

        // STEP 5: Adaptive scheduling and edge placement.
        executeOrchestration(
                batchId,
                securityResults);

        System.out.println(
                "\nBatch " + batchId
                + " completed. Predicted class: "
                + classifier.getClassName(prediction));
    }

    // Run all sensor batches.
    public void runSimulation() {

        System.out.println("======================================");
        System.out.println("STEM MULTISENSOR EDGE MONITORING");
        System.out.println("======================================");

        for (int batch = 0; batch < TOTAL_BATCHES; batch++) {

            processReadingBatch(batch);
        }

        System.out.println("\n========== FINAL PLACEMENT HISTORY ==========");

        orchestration.printPlacementHistory();

        System.out.println("\n======================================");
        System.out.println("STEM PROCESSING COMPLETED");
        System.out.println("======================================");
    }

    public static void main(String[] args) {

        STEMProcessingPipeline pipeline =
                new STEMProcessingPipeline();

        pipeline.runSimulation();
    }
}
