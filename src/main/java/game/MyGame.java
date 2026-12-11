package game;

import java.util.ArrayList;
import java.util.List;

import game.engine.Game;
import game.engine.Input;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * CS 3.3.0 My Game - YOUR game goes here.
 *
 * Plan it first in GAME-DESIGN.md. Then build it one small iteration at a time:
 *   Iteration 1 (MVP): the smallest version that is a game - something to control, a goal, a way to lose.
 *   Iterations 2, 3, ...: add one feature at a time, on its own branch, with small commits.
 *
 * The framework (the game.engine package) already does the window, the game loop, the keyboard and
 * mouse, the title screen, pausing (P), the score, and the game-over screen. Look at
 * game/example/CatchTheStars.java to see a whole small game built with it.
 *
 * Make each thing in your game its own class that extends GameObject (like Basket and Star).
 */
public class MyGame extends Game {

    // ----- Constants: name your numbers (UPPER_SNAKE_CASE, static final) -----
    private static final Color BACKGROUND = Color.web("#406a37");
    private static final Color PATHCOLOR = Color.web("#2a4324");
    private static final double[][] PATH = {
        {600, 600}, {600, 275}, {200, 275}, {200, -50}
    };
    private static final int PATH_THICKNESS = 20;
    private static final int PATH_OFFSET = PATH_THICKNESS / 2;
    private static final int VELOCITY = 100;
    public static final double SPAWN_SECONDS = 5;
    private final List<Enemy> enemies = new ArrayList<>();
    private final Waves waves = new Waves(1);

    // ----- Game state: your objects, lists, timers, lives ... -----

    Enemy enemy = new Enemy(PATH, VELOCITY);
    private double spawnTimer;
    int lives = 50;
    private final List<Enemy> toRemove = new ArrayList<>();

    @Override
    public String getTitle() {
        return "Tower Defense";
    }

    /** TODO: tell the player how to play (one short line each). */
    @Override
    public String[] getInstructions() {
        return new String[] {
            "Defend your Castle from the Void.",
            "Place down Towers to kill the Void before they reach your Castle.",
            "P to pause"
        };
    }

    /** Sets up a NEW game. Called every time the player starts or restarts. */
    @Override
    public void reset() {
        lives = 50;
        enemies.clear();
        toRemove.clear();
        spawnTimer = 0;
    }

    /**
     * Changes the game a little, about 60 times a second.
     *   - read the input and move the player
     *   - move everything else
     *   - check what touches what (intersects)
     *   - add score, lose lives, call gameOver() when the player loses
     */
    @Override
    public void update(double seconds, Input input) {

        spawnTimer += seconds;
        if (spawnTimer >= waves.getSpawnSeconds()) {
            spawnTimer -= waves.getSpawnSeconds();
            if (waves.getNumberEnemies() > 0) {
                addEnemy(new Enemy(PATH, -VELOCITY));
                waves.minusNumberEnemies();
            } else {
                waves.addWaveNumber();
                waves.start();
            }
        }
        enemies.removeIf(e -> !e.isAlive());
        for (Enemy enemy : enemies) {
            checkEnemyHealth(enemy);
                if (enemy.getPathPointNumber() == 1) {
                enemy.setVelocity(0, -VELOCITY);
            } else if (enemy.getPathPointNumber() == 2) {
                enemy.setVelocity(-VELOCITY, 0);
            } else if (enemy.getPathPointNumber() == 3) {
                enemy.setVelocity(0, -VELOCITY);
            }
            enemy.update(seconds);
         if (enemy.getX() <= PATH[enemy.getPathPointNumber()][0] && enemy.getY() <= PATH[enemy.getPathPointNumber()][1]) {
            enemy.setPosition(PATH[enemy.getPathPointNumber()][0], PATH[enemy.getPathPointNumber()][1]);
            if (enemy.getPathPointNumber() >= 3) {
                enemy.destroy();
                lives--;
            } else {
                enemy.addPathPointNumber();
            }
            }
        }

        enemies.removeIf(e -> !e.isAlive());

        if (lives == 0) {
            gameOver();
        }
    }
    /** Draws everything, back to front. */
    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(BACKGROUND);
        gc.fillRect(0, 0, WIDTH, HEIGHT);
        gc.setFill(PATHCOLOR);
        for (int i = PATH.length - 1; i > 0; i--) {
            gc.fillRect(PATH[i][0] - PATH_OFFSET, PATH[i][1] - PATH_OFFSET, Math.max(PATH[i - 1][0] - PATH[i][0], 50) + PATH_THICKNESS, Math.max(PATH[i - 1][1] - PATH[i][1], 50) + PATH_THICKNESS);
        }

        // TODO: draw your objects, then the score on top.
        drawText(gc, "Lives = " + lives, WIDTH - 160, 0, 32, Color.WHITE);
        for (Enemy enemy : enemies) {
            enemy.render(gc);
        }
    }

    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    }

    public void checkEnemyHealth(Enemy enemy) {
        if (enemy.getHealth() <= 0) enemy.destroy();
    }
}
