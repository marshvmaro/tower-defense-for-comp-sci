package game;

import game.engine.GameObject;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Enemy extends GameObject {

    private static final double SIZE = 50;
    private static final int MAX_HEALTH = 20;

    private int health;
    int pathPointNumber;
    boolean moneyAwarded = false;

    public Enemy(double[][] path, double velocity) {
        super(path[0][0], path[0][1], SIZE, SIZE);
        health = 20;
        vy = velocity;
        pathPointNumber = 1;
        moneyAwarded = false;
    }

    @Override
    public void render(GraphicsContext gc) {
        // TODO Auto-generated method stub
        gc.setFill(Color.BLACK);
        gc.fillRect(x, y, SIZE, SIZE);
        gc.fillText("" + health, x + 10, y - 15, 50);
    }

    public int getPathPointNumber() {
        return pathPointNumber;
    }
    
    public void addPathPointNumber() {
        pathPointNumber++;
    }

    public boolean getMoneyAwarded() {
        return moneyAwarded;
    }

    public boolean setMoneyAwarded() {
        moneyAwarded = true;
        return moneyAwarded;
    }

    public int getHealth() {
        return health;
    }

    public void damage(int damage) {
        health -= damage;
    }

    private double calcHealthBar() {
        double calcHealth = health/MAX_HEALTH * SIZE;
        return calcHealth;
    }
}