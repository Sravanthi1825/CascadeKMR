
package org.fog.test.cascadekmr;

public class MissionCriticality {

    private double kappa;

    public MissionCriticality(double kappa) {
        this.kappa = kappa;
    }

    public double calculateCriticality(double missionValue) {

        double boundedValue =
                Math.max(0, Math.min(10, missionValue));

        return Math.exp(kappa * boundedValue / 10.0);
    }

    public double calculateWeight() {
        return calculateCriticality(5);
    }
}
