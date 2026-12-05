package game.engine;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

/**
 * Runs a Game one frame at a time and switches between the screens in GameState.
 * GameApp calls tick() and render() about 60 times a second. The autograder uses it too.
 *
 * Framework file - you don't need to change it.
 */
public class GameEngine {

    /** Longest frame we allow, in seconds, so a hiccup doesn't make things jump through walls. */
    public static final double MAX_FRAME_SECONDS = 0.05;

    private final Game game;
    private final Input input = new Input();
    private GameState state = GameState.TITLE;
    public static boolean gameStarted = false;

    public GameEngine(Game game) {
        this.game = game;
    }

    /** One step of the game loop. */
    public void tick(double seconds) {
        double dt = Math.min(seconds, MAX_FRAME_SECONDS);
        switch (state) {
            case TITLE:
                if (input.wasPressed(KeyCode.ENTER, KeyCode.SPACE)) {
                    start();
                }
                break;
            case PLAYING:
                if (input.wasPressed(KeyCode.P)) {
                    state = GameState.PAUSED;
                } else {
                    game.update(dt, input);
                    if (game.isGameOver()) {
                        state = GameState.GAME_OVER;
                    }
                }
                break;
            case PAUSED:
                if (input.wasPressed(KeyCode.P)) {
                    state = GameState.PLAYING;
                }
                break;
            case GAME_OVER:
                if (input.wasPressed(KeyCode.ENTER)) {
                    start();
                } else if (input.wasPressed(KeyCode.ESCAPE)) {
                    state = GameState.TITLE;
                }
                break;
            default:
                break;
        }
        input.endFrame();
    }

    private void start() {
        game.startNewGame();
        state = GameState.PLAYING;
    }

    /** Draws the current screen. */
    public void render(GraphicsContext gc) {
        switch (state) {
            case TITLE:
                game.drawTitleScreen(gc);
                break;
            case PLAYING:
                game.render(gc);
                break;
            case PAUSED:
                game.render(gc);
                game.drawPausedScreen(gc);
                break;
            case GAME_OVER:
                game.render(gc);
                game.drawGameOverScreen(gc);
                break;
            default:
                break;
        }
    }

    public GameState getState() {
        return state;
    }

    public Input getInput() {
        return input;
    }

    public Game getGame() {
        return game;
    }
}
