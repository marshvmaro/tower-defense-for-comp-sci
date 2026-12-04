package game;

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
    private static final Color TEXT = Color.web("#ffffff");

    // ----- Game state: your objects, lists, timers, lives ... -----
    int lives;
    int money;
    int enemySpeed;
    int round;
    double mouseX;
    double mouseY;
    boolean towerSelected = false;


    /** TODO: give your game its own name. */
    @Override
    public String getTitle() {
        return "My Game";
    }

    /** TODO: tell the player how to play (one short line each). */
    @Override
    public String[] getInstructions() {
        return new String[] {
            "Esc to pause",
        };
    }

    /** Sets up a NEW game. Called every time the player starts or restarts. */
    @Override
    public void reset() {
        // TODO: create your player, empty your lists, set lives and timers.
        lives = 100;
        money = 500;
        enemySpeed = 1;
        round = 0;
        TowerHandler.towerPositions.clear();
        TowerRegistry registry = TowerLoader.load();

        TowerData archer = registry.getTowers().get("archer");

        System.out.println(archer.getDamage());
        System.out.println(archer.getImage());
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
        if (input.isMouseDown() && towerSelected) {
            mouseX = input.getMouseX();
            mouseY = input.getMouseY();
        }
        TowerHandler.clearTowers();
    }

    /** Draws everything, back to front. */
    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(BACKGROUND);
        gc.fillRect(0, 0, WIDTH, HEIGHT);
        // TODO: draw your objects, then the score on top.
        drawCenteredText(gc, "Tower Defense Game", 270, 32, TEXT);
    }
}
