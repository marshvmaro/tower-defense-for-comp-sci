package game;

import game.engine.GameObject;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Enemy extends GameObject {

    private static final double SIZE = 50;

    int health;
    int pathPointNumber;

    public Enemy(double[][] path, double velocity) {
        super(path[0][0], path[0][1], SIZE, SIZE);
        health = 20;
        vy = velocity;
        pathPointNumber = 1;
    }

    @Override
    public void render(GraphicsContext gc) {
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
}
