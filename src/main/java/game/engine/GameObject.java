package game.engine;

import javafx.scene.canvas.GraphicsContext;

/**
 * Anything in your game that has a position and a size: the player, enemies, coins, bullets, walls.
 *
 * Make your own kinds of objects by EXTENDING this class:
 *
 *   public class Coin extends GameObject {
 *       public Coin(double x, double y) {
 *           super(x, y, 20, 20);                  // position and size
 *       }
 *       public void render(GraphicsContext gc) {  // you must say how it looks
 *           gc.setFill(Color.GOLD);
 *           gc.fillOval(x, y, width, height);
 *       }
 *   }
 *
 * (x, y) is the TOP-LEFT corner of the object's box. Velocity (vx, vy) is in pixels per SECOND.
 *
 * Framework file - you don't need to change it.
 */
public abstract class GameObject {

    protected double x;
    protected double y;
    protected double width;
    protected double height;
    /** Speed to the right, in pixels per second (negative = left). */
    protected double vx;
    /** Speed downward, in pixels per second (negative = up). */
    protected double vy;

    private boolean alive = true;

    protected GameObject(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /**
     * Changes the object a little each frame. By default it just moves by its velocity.
     * Override it to give the object its own behavior (call move(seconds) if it should still move).
     */
    public void update(double seconds) {
        move(seconds);
    }

    /** Draws the object. Every kind of object decides how it looks. */
    public abstract void render(GraphicsContext gc);

    /** Moves by the velocity: x += vx * seconds, y += vy * seconds. */
    public void move(double seconds) {
        x += vx * seconds;
        y += vy * seconds;
    }

    // ------------------------------------------------------------ touching

    /** True if this object's box overlaps the other object's box. */
    public boolean intersects(GameObject other) {
        return x < other.x + other.width && other.x < x + width
                && y < other.y + other.height && other.y < y + height;
    }

    /** True if the point (px, py) - for example the mouse - is inside this object's box. */
    public boolean contains(double px, double py) {
        return px >= x && px < x + width && py >= y && py < y + height;
    }

    /** Pushes the object back inside a screen of this size if any part of it went off the edge. */
    public void keepInside(double screenWidth, double screenHeight) {
        x = Math.max(0, Math.min(x, screenWidth - width));
        y = Math.max(0, Math.min(y, screenHeight - height));
    }

    /** True if the object is COMPLETELY off a screen of this size (a good time to remove it). */
    public boolean isOffScreen(double screenWidth, double screenHeight) {
        return x + width < 0 || x > screenWidth || y + height < 0 || y > screenHeight;
    }

    // ------------------------------------------------------------ removing

    /** Marks the object as gone. Remove dead objects from a list with:  list.removeIf(o -> !o.isAlive()); */
    public void destroy() {
        alive = false;
    }

    public boolean isAlive() {
        return alive;
    }

    // ------------------------------------------------------------ getters and setters

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getCenterX() {
        return x + width / 2;
    }

    public double getCenterY() {
        return y + height / 2;
    }

    public double getVx() {
        return vx;
    }

    public double getVy() {
        return vy;
    }

    public void setPosition(double newX, double newY) {
        x = newX;
        y = newY;
    }

    public void setVelocity(double newVx, double newVy) {
        vx = newVx;
        vy = newVy;
    }
}
