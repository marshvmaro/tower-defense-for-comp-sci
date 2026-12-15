package game;

public class Tower {
    private String type;
    private double x;
    private double y;
    private double lastFire;

    public Tower(String type, double x, double y, double lastFire) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.lastFire = lastFire;
    }

    public String getType() {
        return type;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getLastFire() {
        return lastFire;
    }

    public double setLastFire(double firedLast) {
        lastFire = firedLast;
        return lastFire;
    }
}