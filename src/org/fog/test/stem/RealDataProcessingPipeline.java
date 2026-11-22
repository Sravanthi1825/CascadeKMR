
package org.fog.test.stem;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.fog.test.stem.sensor.RealSensorDataLoader;
import org.fog.test.stem.sensor.RealSensorDataLoader.RealSensorSample;
import org.fog.test.stem.sensor.RealDataPreprocessor;

import org.fog.test.stem.security.RealSecurityAnalyzer;
import org.fog.test.stem.security.RealSecurityAnalyzer.RealSecurityResult;

import org.fog.test.stem.fusion.RealSensorFusion;
import org.fog.test.stem.fusion.RealSensorFusion.FusionResult;

import org.fog.test.stem.model.RealSTEMFeature;

public class RealDataProcessingPipeline {

    private static final int MAX_ROWS_PER_FILE = Integer.MAX_VALUE;

    private final RealSensorDataLoader loader;
    private final RealDataPreprocessor preprocessor;
    private final RealSecurityAnalyzer securityAnalyzer;
    private final RealSensorFusion sensorFusion;

    public RealDataProcessingPipeline() {

        loader = new RealSensorDataLoader();
        preprocessor = new RealDataPreprocessor();
        securityAnalyzer = new RealSecurityAnalyzer();
        sensorFusion = new RealSensorFusion();
    }

    public void run() {

        System.out.println("\n======================================");
        System.out.println(" REAL STEM DATA PROCESSING PIPELINE");
        System.out.println("======================================");

        String datasetPath = "dataset/dataset_twosources_downsampled";

        try {

            // STEP 1: Load the complete dataset
            System.out.println("\nSTEP 1: Loading real dataset");

            List<RealSensorSample> samples =
                    loader.loadFolder(datasetPath, MAX_ROWS_PER_FILE);

            if (samples.size() < 10) {
                throw new IllegalStateException(
                        "Not enough samples were loaded.");
            }

            System.out.println("Total loaded samples: " + samples.size());

            // STEP 2: Save all original sensor data
            Files.createDirectories(Paths.get("results"));

            String rawPath = "results/STEM_All_Raw_Data.csv";

            exportRawData(samples, rawPath);

            System.out.println("Raw dataset saved: " + rawPath);

            // STEP 3: Split training and testing data
            int trainingSize = (int) (samples.size() * 0.80);

            List<RealSensorSample> trainingSamples =
                    new ArrayList<>(
                            samples.subList(0, trainingSize));

            List<RealSensorSample> testingSamples =
                    new ArrayList<>(
                            samples.subList(trainingSize, samples.size()));

            System.out.println("\nSTEP 2: Dataset splitting");

            System.out.println(
                    "Training samples: " + trainingSamples.size());

            System.out.println(
                    "Testing samples: " + testingSamples.size());

            // STEP 4: Fit preprocessor
            System.out.println("\nSTEP 3: Fitting preprocessor");

            preprocessor.fit(trainingSamples);

            System.out.println("Preprocessor fitted successfully.");

            // STEP 5: Prepare processed CSV
            String processedPath =
                    "results/STEM_Processed_Results.csv";

            int processed = 0;

            try (BufferedWriter writer =
                    new BufferedWriter(new FileWriter(processedPath))) {

                writeProcessedHeader(writer);

                // STEP 6: Process testing samples
                System.out.println(
                        "\nSTEP 4: Real sensor processing");

                securityAnalyzer.reset();

                for (int i = 0; i < testingSamples.size(); i++) {

                    RealSensorSample sample = testingSamples.get(i);

                    // Reset temporal history when source file changes
                    if (i == 0 ||
                            !sample.sourceFile.equals(
                                    testingSamples.get(i - 1).sourceFile)) {

                        securityAnalyzer.reset();
                    }

                    // Normalize sensor readings
                    double[] normalizedValues =
                            preprocessor.transform(sample);

                    // Analyze sensor security
                    RealSecurityResult[] securityResults =
                            securityAnalyzer.analyze(sample);

                    // Reliability-weighted sensor fusion
                    FusionResult fusionResult =
                            sensorFusion.fuse(
                                    normalizedValues,
                                    securityResults);

                    // Extract 26 features
                    RealSTEMFeature feature =
                            new RealSTEMFeature(
                                    fusionResult,
                                    securityResults);

                    // Save this processed sample
                    writeProcessedRow(
                            writer,
                            processed + 1,
                            sample,
                            fusionResult,
                            securityResults,
                            feature
                    );

                    processed++;

                    // Display first five samples
                    if (processed <= 5) {

                        System.out.println(
                                "\nProcessed sample: " + processed);

                        System.out.println(
                                "Source: " + sample.sourceFile);

                        System.out.println(
                                "Timestamp: " + sample.timestamp);

                        System.out.println(
                                "Fused value: "
                                + format(fusionResult.fusedValue));

                        System.out.println(
                                "Average reliability: "
                                + format(fusionResult.averageReliability));

                        System.out.println(
                                "Feature count: "
                                + feature.featureVector.length);

                        System.out.println("Channel security results:");

                        for (RealSecurityResult result : securityResults) {

                            System.out.println(
                                    result.sensorName
                                    + " | Risk: "
                                    + format(result.securityRiskScore)
                                    + " | Status: "
                                    + result.status);
                        }
                    }
                }
            }

            // STEP 7: Final results
            System.out.println("\n======================================");
            System.out.println("REAL DATA PROCESSING COMPLETED");
            System.out.println("======================================");

            System.out.println(
                    "Total loaded samples: " + samples.size());

            System.out.println(
                    "Training samples: " + trainingSamples.size());

            System.out.println(
                    "Testing samples: " + testingSamples.size());

            System.out.println(
                    "Processed test samples: " + processed);

            System.out.println(
                    "Feature dimensions: " + RealSTEMFeature.FEATURE_COUNT);

            System.out.println("\nCSV FILES CREATED:");

            System.out.println(rawPath);
            System.out.println(processedPath);

        } catch (Exception e) {

            System.out.println(
                    "REAL DATA PIPELINE ERROR: " + e.getMessage());

            e.printStackTrace();
        }
    }

    // Export all original dataset samples
    private void exportRawData(
            List<RealSensorSample> samples,
            String filePath) throws IOException {

        try (BufferedWriter writer =
                new BufferedWriter(new FileWriter(filePath))) {

            writer.write(
                    "Sample_ID,Source_File,Timestamp,Temperature,Humidity,"
                    + "Gas_1,Gas_2,Gas_3,Gas_4,Gas_5,Gas_6,Gas_7,Gas_8");

            writer.newLine();

            for (int i = 0; i < samples.size(); i++) {

                RealSensorSample sample = samples.get(i);

                StringBuilder row = new StringBuilder();

                row.append(i + 1).append(",");
                row.append(csv(sample.sourceFile)).append(",");
                row.append(sample.timestamp).append(",");
                row.append(sample.temperature).append(",");
                row.append(sample.humidity);

                for (double gasValue : sample.gasSensors) {
                    row.append(",").append(gasValue);
                }

                writer.write(row.toString());
                writer.newLine();
            }
        }
    }

    // Create processed CSV column names
    private void writeProcessedHeader(
            BufferedWriter writer) throws IOException {

        List<String> headers = new ArrayList<>();

        headers.add("Sample_ID");
        headers.add("Source_File");
        headers.add("Timestamp");
        headers.add("Temperature");
        headers.add("Humidity");

        for (int i = 1; i <= 8; i++) {
            headers.add("Gas_" + i);
        }

        headers.add("Fused_Value");
        headers.add("Total_Reliability");
        headers.add("Average_Reliability");

        for (int i = 1; i <= RealSTEMFeature.FEATURE_COUNT; i++) {
            headers.add("Feature_" + i);
        }

        for (int i = 0; i < 10; i++) {
            String sensor = getSensorName(i);

            headers.add(sensor + "_Risk");
            headers.add(sensor + "_Reliability");
            headers.add(sensor + "_Status");
        }

        writeRow(writer, headers);
    }

    // Save one processed testing sample
    private void writeProcessedRow(
            BufferedWriter writer,
            int sampleId,
            RealSensorSample sample,
            FusionResult fusion,
            RealSecurityResult[] securityResults,
            RealSTEMFeature feature) throws IOException {

        List<String> values = new ArrayList<>();

        values.add(String.valueOf(sampleId));
        values.add(sample.sourceFile);
        values.add(String.valueOf(sample.timestamp));
        values.add(String.valueOf(sample.temperature));
        values.add(String.valueOf(sample.humidity));

        for (double gasValue : sample.gasSensors) {
            values.add(String.valueOf(gasValue));
        }

        values.add(format(fusion.fusedValue));
        values.add(format(fusion.totalReliability));
        values.add(format(fusion.averageReliability));

        for (double featureValue : feature.featureVector) {
            values.add(format(featureValue));
        }

        for (RealSecurityResult result : securityResults) {

            values.add(format(result.securityRiskScore));
            values.add(format(result.reliabilityScore));
            values.add(result.status);
        }

        writeRow(writer, values);
    }

    // Write a CSV row safely
    private void writeRow(
            BufferedWriter writer,
            List<String> values) throws IOException {

        StringBuilder row = new StringBuilder();

        for (int i = 0; i < values.size(); i++) {

            if (i > 0) {
                row.append(",");
            }

            row.append(csv(values.get(i)));
        }

        writer.write(row.toString());
        writer.newLine();
    }

    // Escape commas, quotes and special characters
    private String csv(String value) {

        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // Format decimal values consistently
    private String format(double value) {

        return String.format(Locale.US, "%.8f", value);
    }

    // Sensor names for CSV headings
    private String getSensorName(int index) {

        if (index == 0) return "Temperature";
        if (index == 1) return "Humidity";

        return "Gas_" + (index - 1);
    }

    public static void main(String[] args) {

        RealDataProcessingPipeline pipeline =
                new RealDataProcessingPipeline();

        pipeline.run();
    }
}
