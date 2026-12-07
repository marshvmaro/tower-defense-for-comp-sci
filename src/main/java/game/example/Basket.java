package game.example;

import game.engine.Game;
import game.engine.GameObject;
import game.engine.Input;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** The player in Catch the Stars: a basket that slides left and right along the bottom. */
public class Basket extends GameObject {

    public static final double WIDTH = 100;
    public static final double HEIGHT = 24;
    /** How fast the basket slides, in pixels per second. */
    public static final double SPEED = 450;
    /** How far above the bottom of the screen the basket sits. */
    public static final double BOTTOM_GAP = 30;

    private static final Color BODY = Color.web("#b5651d");
    private static final Color RIM = Color.web("#8b4513");

    public Basket() {
        super((Game.WIDTH - WIDTH) / 2, Game.HEIGHT - BOTTOM_GAP - HEIGHT, WIDTH, HEIGHT);
    }

    /** Slides with LEFT/RIGHT or A/D and stays on the screen. */
    public void update(double seconds, Input input) {
        vx = SPEED * input.horizontal();
        move(seconds);
        keepInside(Game.WIDTH, Game.HEIGHT);
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(BODY);
        gc.fillRoundRect(x, y, width, height, 10, 10);
        gc.setFill(RIM);
        gc.fillRect(x, y, width, 6);
    }
}
