package game;

public class Time {
    final double TPS = 60;

    int cooldownTimer;

    public boolean wait1000milli() {
        for (int i = 0; i <= 1000; i++){
            // System.out.println(i);
        }
        return true;
    }

    public boolean waitCustomSeconds(double c) {
        for (int i = 0; i <= c; c++){
            // System.out.println(i);
        }
        return true;
    }
}
