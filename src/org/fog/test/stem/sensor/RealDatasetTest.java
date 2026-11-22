
package org.fog.test.stem.sensor;

import java.util.List;

import org.fog.test.stem.sensor.RealSensorDataLoader.RealSensorSample;

public class RealDatasetTest {

    public static void main(String[] args) {

        RealSensorDataLoader loader =
                new RealSensorDataLoader();

        String path =
                "dataset/dataset_twosources_downsampled";

        try {

            List<RealSensorSample> samples =
                    loader.loadFolder(path, 100);

            loader.printSamples(samples);

        } catch (Exception e) {

            System.out.println(
                    "Dataset loading failed: " + e.getMessage());

            e.printStackTrace();
        }
    }
}
