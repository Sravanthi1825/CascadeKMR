
package org.fog.test.cascadekmr;

public class HazardModel {

    private double initialX, initialY;
    private double x, y;

    private double hazardSpeed;
    private double hazardDirection;
    private double severity;
    private double lambda;

    public HazardModel(double initialX, double initialY,
                       double hazardSpeed,
                       double hazardDirection,
                       double severity, double lambda) {

        this.initialX = initialX;
        this.initialY = initialY;
        this.x = initialX;
        this.y = initialY;

        this.hazardSpeed = hazardSpeed;
        this.hazardDirection = hazardDirection;
        this.severity = severity;
        this.lambda = lambda;
    }

    public void updatePosition(double time) {
        x = initialX +
            hazardSpeed * time * Math.cos(hazardDirection);

        y = initialY +
            hazardSpeed * time * Math.sin(hazardDirection);
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getSpeed() { return hazardSpeed; }
    public double getSeverity() { return severity; }

    public void setSeverity(double severity) {
        this.severity = Math.max(0, Math.min(10, severity));
    }

    public double calculateDistance(
            FogNodeCreator.FogNode node) {

        double dx = x - node.getX();
        double dy = y - node.getY();

        return Math.sqrt(dx * dx + dy * dy);
    }

    public double calculateRisk(
            FogNodeCreator.FogNode node) {

        double distance = calculateDistance(node);

        return Math.exp(-lambda * distance) * severity;
    }

    public double calculateTTI(
            FogNodeCreator.FogNode node) {

        if (hazardSpeed <= 0) {
            return Double.POSITIVE_INFINITY;
        }

        return calculateDistance(node) / hazardSpeed;
    }

    public void displayHazardInformation() {
        System.out.println(
            "Hazard position: (" + x + ", " + y +
            ") | Speed: " + hazardSpeed +
            " | Intensity: " + severity);
    }
}
