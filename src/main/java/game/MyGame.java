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
    private static final Color BACKGROUND = Color.web("#1b263b");
    private static final double[][] PATH = {
        {600, 500}, {600, 300}, {200, 300}, {200, -50}
    };
    private static final int VELOCITY = 100;
    public static final double SPAWN_SECONDS = 5;
    private final List<Enemy> enemies = new ArrayList<>();

    // ----- Game state: your objects, lists, timers, lives ... -----

    Enemy enemy = new Enemy(PATH, VELOCITY);
    int pathPointNumber = 1;
    private double spawnTimer;
    int lives = 3;
    private static final Color TEXT = Color.web("#ffffff");

    // ----- Game state: your objects, lists, timers, lives ... -----
    int lives;
    int money;
    int enemySpeed;
    int round;
    double mouseX;
    double mouseY;
    String towerPicked;
    public static boolean mapPicked = false;

    private List<Tower> placedTowers = new ArrayList<>();

    public void selectTower(String tower) {
        towerPicked = tower;
    }

    /** TODO: give your game its own name. */
    @Override
    public String getTitle() {
        return "Tower Defense";
    }

    /** TODO: tell the player how to play (one short line each). */
    @Override
    public String[] getInstructions() {
        return new String[] {
            "Esc to pause",
        };
    }

    private TowerRegistry registry;
    /** Sets up a NEW game. Called every time the player starts or restarts. */
    @Override
    public void reset() {
        // TODO: create your player, empty your lists, set lives and timers.
        enemies.clear();
        spawnTimer = 0;
        lives = 100;
        money = 500;
        enemySpeed = 1;
        round = 0;
        TowerHandler.towerPositions.clear();
        placedTowers.clear();
        registry = TowerLoader.load();
        System.out.println("Registry loaded!");
        System.out.println("JSON loaded");
        registry.getImage("archer");
        registry.getImage("cannon");
        System.out.println("Images loaded");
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
        // TODO
        spawnTimer += seconds;
        if (spawnTimer >= SPAWN_SECONDS) {
            spawnTimer -= SPAWN_SECONDS;
            addEnemy(new Enemy(PATH, -VELOCITY));
        }

        for (Enemy enemy : enemies) {
                if (enemy.getPathPointNumber() == 1) {
                enemy.setVelocity(0, -VELOCITY);
                enemy.update(seconds);
            } else if (enemy.getPathPointNumber() == 2) {
                enemy.setVelocity(-VELOCITY, 0);
                enemy.update(seconds);
            } else if (enemy.getPathPointNumber() == 3) {
                enemy.setVelocity(0, -VELOCITY);
                enemy.update(seconds);
            }
         if (enemy.getX() <= PATH[enemy.getPathPointNumber()][0] && enemy.getY() <= PATH[enemy.getPathPointNumber()][1]) {
            enemy.setPosition(PATH[enemy.getPathPointNumber()][0], PATH[enemy.getPathPointNumber()][1]);
            if (enemy.getPathPointNumber() >= 3) {
                enemy.destroy();
                lives--;
            } else {
                enemy.addPathPointNumber();
            }
            }
        enemies.removeIf(e -> !e.isAlive());
        }
        if (lives == 0) {
            gameOver();
        }
    }
        if (towerPicked != null && !towerPicked.isEmpty()) {
            mouseX = input.getMouseX();
            mouseY = input.getMouseY();

            if (input.wasClicked()) {
                placedTowers.add(new Tower(towerPicked, mouseX, mouseY));
                towerPicked = "";
            }
        }
    }

    /** Draws everything, back to front. */
    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(BACKGROUND);
        gc.fillRect(0, 0, WIDTH, HEIGHT);

        // TODO: draw your objects, then the score on top.
        drawCenteredText(gc, "lives = " + lives, 270, 32, Color.WHITE);
        for (Enemy enemy : enemies) {
            enemy.render(gc);
                    for (Tower tower : placedTowers) {
            gc.drawImage(
                registry.getImage(tower.getType()),
                tower.getX()-24,
                tower.getY()-24,
                48,
                48
            );
        }

        if (towerPicked != null && !towerPicked.isEmpty()) {
            gc.drawImage(
                registry.getImage(towerPicked),
                mouseX-24,
                mouseY-24,
                48,
                48
            );
        }

        }
    }

    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    }
}
