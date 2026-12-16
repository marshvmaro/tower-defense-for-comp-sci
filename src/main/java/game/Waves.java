package game;

public class Waves {
    private int numberEnemies;
    private double spawnSeconds;
    private int waveNumber;
    
    public Waves (int waveNumber) {
        this.waveNumber = waveNumber;
        numberEnemies = 5;
        spawnSeconds = 5;
    }

    public void start() {
        if (waveNumber <= 5) {
            spawnSeconds = 5;
            numberEnemies = 5;
        } else if (waveNumber <= 10) {
            spawnSeconds = 4;
            numberEnemies = 10;
        } else if (waveNumber <= 15) {
            spawnSeconds = 3;
            numberEnemies = 15;
        } else if (waveNumber < 20) {
            spawnSeconds = 2;
            numberEnemies = 20;
        } else if (waveNumber == 20) {
            spawnSeconds = 0.01;
            numberEnemies = 200000000;
        }
    }

    public int getWaveNumber() {
        return waveNumber;
    }

    public int getNumberEnemies() {
        return numberEnemies;
    }

    public void setWaveNumber(int number) {
        waveNumber = number;
    }

    public double getSpawnSeconds() {
        return spawnSeconds;
    }

    public void minusNumberEnemies() {
        numberEnemies--;
    }

    public void addWaveNumber() {
        waveNumber++;
    }
}
