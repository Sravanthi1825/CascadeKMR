
package org.fog.test.stem.sensor;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class RealSensorDataLoader {

    public static class RealSensorSample {

        public double timestamp;
        public double temperature;
        public double humidity;
        public double[] gasSensors;
        public String sourceFile;

        public RealSensorSample(
                double timestamp,
                double temperature,
                double humidity,
                double[] gasSensors,
                String sourceFile) {

            this.timestamp = timestamp;
            this.temperature = temperature;
            this.humidity = humidity;
            this.gasSensors = gasSensors;
            this.sourceFile = sourceFile;
        }
    }

    // Load real sensor measurements from a folder.
    public List<RealSensorSample> loadFolder(
            String folderPath,
            int maxRowsPerFile) throws IOException {

        List<RealSensorSample> samples = new ArrayList<>();

        File folder = new File(folderPath);

        if (!folder.exists() || !folder.isDirectory()) {
            throw new IOException(
                    "Dataset folder not found: " + folderPath);
        }

        File[] files = folder.listFiles(File::isFile);

        if (files == null || files.length == 0) {
            throw new IOException("No dataset files found.");
        }

        Arrays.sort(files, Comparator.comparing(File::getName));

        for (File file : files) {

            int rowsRead = 0;

            try (BufferedReader reader =
                    new BufferedReader(new FileReader(file))) {

                String line;

                while ((line = reader.readLine()) != null) {

                    if (rowsRead >= maxRowsPerFile) {
                        break;
                    }

                    if (line.trim().isEmpty()) {
                        continue;
                    }

                    String[] columns = line.trim().split(",");

                    if (columns.length != 11) {
                        continue;
                    }

                    try {

                        double timestamp =
                                Double.parseDouble(columns[0].trim());

                        double temperature =
                                Double.parseDouble(columns[1].trim());

                        double humidity =
                                Double.parseDouble(columns[2].trim());

                        double[] gas = new double[8];

                        for (int i = 0; i < 8; i++) {
                            gas[i] = Double.parseDouble(
                                    columns[i + 3].trim());
                        }

                        samples.add(new RealSensorSample(
                                timestamp,
                                temperature,
                                humidity,
                                gas,
                                file.getName()
                        ));

                        rowsRead++;

                    } catch (NumberFormatException e) {
                        // Skip invalid rows.
                    }
                }
            }
        }

        return samples;
    }

    // Display a few loaded measurements.
    public void printSamples(List<RealSensorSample> samples) {

        System.out.println("\n========== REAL DATASET ==========");

        System.out.println("Total samples: " + samples.size());

        int count = Math.min(5, samples.size());

        for (int i = 0; i < count; i++) {

            RealSensorSample sample = samples.get(i);

            System.out.println("\nSample " + (i + 1));

            System.out.println("Time: " + sample.timestamp);

            System.out.println(
                    "Temperature: " + sample.temperature);

            System.out.println(
                    "Humidity: " + sample.humidity);

            System.out.println(
                    "Gas sensors: " + Arrays.toString(
                            sample.gasSensors));

            System.out.println(
                    "Source file: " + sample.sourceFile);
        }
    }
}
