package game.example;

import java.util.ArrayList;
import java.util.List;

import game.engine.Game;
import game.engine.Input;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * A complete small game made with the framework - read it to see how the pieces fit.
 * Catch falling stars with the basket. Each catch is 1 point. Miss 3 and the game is over.
 * Stars fall faster as your score goes up.
 */
public class CatchTheStars extends Game {

    public static final int STARTING_LIVES = 3;
    /** Seconds between new stars. */
    public static final double SPAWN_SECONDS = 0.9;
    public static final double START_SPEED = 160;
    /** Extra falling speed for every point scored. */
    public static final double SPEED_PER_POINT = 8;

    private static final Color SKY = Color.web("#0b132b");
    private static final Color GROUND = Color.web("#1c2541");
    private static final Color TEXT = Color.WHITE;

    private Basket basket;
    private final List<Star> stars = new ArrayList<>();
    private int lives;
    private double spawnTimer;

    @Override
    public String getTitle() {
        return "Catch the Stars";
    }

    @Override
    public String[] getInstructions() {
        return new String[] {
            "LEFT / RIGHT (or A / D) to move the basket",
            "Catch the stars - miss 3 and it's over",
            "P to pause",
        };
    }

    @Override
    public void reset() {
        basket = new Basket();
        stars.clear();
        lives = STARTING_LIVES;
        spawnTimer = 0;
    }

    @Override
    public void update(double seconds, Input input) {
        basket.update(seconds, input);

        // A new star every SPAWN_SECONDS.
        spawnTimer += seconds;
        if (spawnTimer >= SPAWN_SECONDS) {
            spawnTimer -= SPAWN_SECONDS;
            double speed = START_SPEED + getScore() * SPEED_PER_POINT;
            addStar(new Star(random(0, WIDTH - Star.SIZE), speed));
        }

        for (Star star : stars) {
            star.update(seconds);
            if (star.intersects(basket)) {
                star.destroy();
                addScore(1);
            } else if (star.getY() > HEIGHT) {
                star.destroy();
                lives--;
            }
        }
        stars.removeIf(s -> !s.isAlive());

        if (lives <= 0) {
            gameOver();
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(SKY);
        gc.fillRect(0, 0, WIDTH, HEIGHT);
        gc.setFill(GROUND);
        gc.fillRect(0, HEIGHT - 20, WIDTH, 20);
        for (Star star : stars) {
            star.render(gc);
        }
        basket.render(gc);
        drawText(gc, "Score: " + getScore(), 16, 12, 24, TEXT);
        drawText(gc, "Lives: " + lives, WIDTH - 120, 12, 24, TEXT);
    }

    // ----- Used by the tests (CatchTheStarsTest) -----

    public void addStar(Star star) {
        stars.add(star);
    }

    public List<Star> getStars() {
        return stars;
    }

    public Basket getBasket() {
        return basket;
    }

    public int getLives() {
        return lives;
    }
}
