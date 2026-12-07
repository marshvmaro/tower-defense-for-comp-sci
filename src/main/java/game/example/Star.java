package game.example;

import game.engine.GameObject;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** A falling star. Catch it with the basket before it hits the ground. */
public class Star extends GameObject {

    public static final double SIZE = 22;
    private static final Color FILL = Color.web("#ffd166");

    /**
     * @param x     left edge
     * @param speed falling speed in pixels per second
     */
    public Star(double x, double speed) {
        super(x, -SIZE, SIZE, SIZE);
        vy = speed;
    }

    // update(seconds) comes from GameObject: it moves the star down by vy * seconds.

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(FILL);
        gc.fillOval(x, y, width, height);
    }
}
