package game;

public class Time {
    final double TPS = 60;

    int cooldownTimer;

    public boolean waitCustomSeconds(double c) {
        for (int i = 0; i <= c; c++){
            System.out.println(i);
        }
        return true;
    }

    public int resetTime(int time) {
        time = 0;
        return 0;
    }
}
