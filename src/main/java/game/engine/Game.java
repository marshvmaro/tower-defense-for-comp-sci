package game.engine;

import java.util.Random;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * The base class for a whole game. Your MyGame EXTENDS it and fills in five methods:
 *
 *   getTitle()          the game's name (shown on the title screen and the window)
 *   getInstructions()   a few lines telling the player how to play
 *   reset()             set everything up for a NEW game (called every time a game starts)
 *   update(seconds, input)   change the game a little: move, collide, score   (~60 times a second)
 *   render(gc)          draw everything, back to front                         (~60 times a second)
 *
 * The framework handles the rest: the window, the game loop, the keyboard and mouse,
 * the title screen, pausing (P), and the game-over screen. Call gameOver() when the player loses.
 *
 * Framework file - you don't need to change it. (You CAN override drawTitleScreen or
 * drawGameOverScreen in MyGame to make your own screens.)
 */
public abstract class Game {

    /** The size of the game window, in pixels. */
    public static final double WIDTH = 800;
    public static final double HEIGHT = 600;

    /** One random-number generator for the whole game. */
    protected static final Random RANDOM = new Random();

    private int score;
    private int highScore;
    private boolean over;

    // ------------------------------------------------------------ you write these in MyGame

    /** The game's name. */
    public abstract String getTitle();

    /** A few short lines telling the player how to play. Shown on the title screen. */
    public String[] getInstructions() {
        return new String[0];
    }

    /** Sets up a brand-new game: the player's starting spot, empty lists, lives, timers ... */
    public abstract void reset();

    /**
     * Changes the game a little. Called about 60 times a second while playing.
     *
     * @param seconds time since the last frame (about 1/60 of a second) - multiply speeds by it
     * @param input   the keyboard and mouse right now
     */
    public abstract void update(double seconds, Input input);

    /** Draws the whole game, from the back to the front. */
    public abstract void render(GraphicsContext gc);

    // ------------------------------------------------------------ score and game over

    /** Ends the game. The framework shows the game-over screen. */
    protected final void gameOver() {
        over = true;
        highScore = Math.max(highScore, score);
    }

    public final boolean isGameOver() {
        return over;
    }

    protected final void addScore(int points) {
        score += points;
    }

    protected final void setScore(int newScore) {
        score = newScore;
    }

    public final int getScore() {
        return score;
    }

    /** The best score since the program started. */
    public final int getHighScore() {
        return Math.max(highScore, score);
    }

    /** Called by the framework when a game starts: score back to 0, then your reset(). */
    public final void startNewGame() {
        score = 0;
        over = false;
        reset();
    }

    // ------------------------------------------------------------ handy helpers

    /** A random decimal number from min (included) up to max (not included). */
    protected static double random(double min, double max) {
        return min + RANDOM.nextDouble() * (max - min);
    }

    /** Draws text with its top-left corner at (x, y). */
    protected static void drawText(GraphicsContext gc, String text, double x, double y, double size, Color color) {
        gc.setFill(color);
        gc.setFont(Font.font("System", FontWeight.BOLD, size));
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setTextBaseline(VPos.TOP);
        gc.fillText(text, x, y);
        gc.setTextBaseline(VPos.BASELINE);
    }

    /** Draws text centered left-to-right on the screen, with its top at y. */
    protected static void drawCenteredText(GraphicsContext gc, String text, double y, double size, Color color) {
        gc.setFill(color);
        gc.setFont(Font.font("System", FontWeight.BOLD, size));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.TOP);
        gc.fillText(text, WIDTH / 2, y);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setTextBaseline(VPos.BASELINE);
    }

    // ------------------------------------------------------------ screens (override to customize)

    /** The title screen: the game's name, the instructions, and "Press ENTER to start". */
    public void drawTitleScreen(GraphicsContext gc) {
        gc.setFill(Color.web("#2b2d42"));
        gc.fillRect(0, 0, WIDTH, HEIGHT);
        drawCenteredText(gc, getTitle(), 150, 56, Color.web("#ffd166"));
        String[] lines = getInstructions();
        for (int i = 0; i < lines.length; i++) {
            drawCenteredText(gc, lines[i], 270 + i * 34, 22, Color.WHITE);
        }
        drawCenteredText(gc, "Press ENTER to start", 500, 26, Color.web("#06d6a0"));
        if (highScore > 0) {
            drawCenteredText(gc, "High score: " + highScore, 545, 18, Color.web("#c9ced8"));
        }
    }

    /** Drawn ON TOP of your last frame when the game ends. */
    public void drawGameOverScreen(GraphicsContext gc) {
        gc.setFill(Color.rgb(0, 0, 0, 0.6));
        gc.fillRect(0, 0, WIDTH, HEIGHT);
        drawCenteredText(gc, "GAME OVER", 190, 64, Color.web("#ef476f"));
        drawCenteredText(gc, "Score: " + score, 290, 32, Color.WHITE);
        drawCenteredText(gc, "High score: " + getHighScore(), 340, 22, Color.web("#c9ced8"));
        drawCenteredText(gc, "ENTER = play again     ESC = title screen", 450, 22, Color.web("#06d6a0"));
    }

    /** Drawn ON TOP of your game while it is paused. */
    public void drawPausedScreen(GraphicsContext gc) {
        gc.setFill(Color.rgb(0, 0, 0, 0.5));
        gc.fillRect(0, 0, WIDTH, HEIGHT);
        drawCenteredText(gc, "PAUSED", 230, 56, Color.WHITE);
        drawCenteredText(gc, "Press P to keep playing", 320, 22, Color.web("#c9ced8"));
    }
}
