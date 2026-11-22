
package org.fog.test.cascadekmr;

public class DroneMobility {

    private double x, y;
    private double speed;
    private double direction;

    public DroneMobility(double x, double y,
                         double speed, double direction) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.direction = direction;
    }

    public void updatePosition(double timeStep) {
        x += speed * timeStep * Math.cos(direction);
        y += speed * timeStep * Math.sin(direction);
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getSpeed() { return speed; }
    public double getDirection() { return direction; }

    public void setSpeed(double speed) {
        this.speed = Math.max(0, speed);
    }

    public double getDistance(FogNodeCreator.FogNode node) {
        double dx = x - node.getX();
        double dy = y - node.getY();

        return Math.sqrt(dx * dx + dy * dy);
    }

    public void displayPosition() {
        System.out.println(
            "Drone position: (" + x + ", " + y +
            ") | Speed: " + speed);
    }
}
