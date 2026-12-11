package autograder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import game.MyGame;
import game.engine.Game;
import game.engine.GameEngine;
import game.engine.GameState;
import game.engine.Input;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelReader;
import javafx.scene.input.KeyCode;

/**
 * Plays YOUR game (MyGame) for 10 seconds with no screen: it presses ENTER to start, then holds
 * the arrow keys, WASD, and SPACE (a different one every half second) and clicks the mouse.
 * If the game ends, it presses ENTER to play again.
 */
@DisplayName("Your game runs")
class MyGameRunsTest {

    private static final double FRAME = 1.0 / 60;
    private static final int FRAMES = 600;   // 10 seconds
    private static final KeyCode[] KEYS = {
        KeyCode.RIGHT, KeyCode.LEFT, KeyCode.UP, KeyCode.DOWN, KeyCode.SPACE,
        KeyCode.D, KeyCode.A, KeyCode.W, KeyCode.S,
    };

    @BeforeAll
    static void startJavaFx() throws Exception {
        FxTestSupport.startToolkit();
    }

    /** What happened during 10 seconds of play. */
    private record Play(PixelReader early, PixelReader later) {
    }

    private static Play play() throws Exception {
        return FxTestSupport.onFx(() -> {
            Canvas canvas = new Canvas(Game.WIDTH, Game.HEIGHT);
            GraphicsContext gc = canvas.getGraphicsContext2D();
            GameEngine engine;
            try {
                engine = new GameEngine(new MyGame());
            } catch (Throwable t) {
                throw new AssertionError("new MyGame() crashed: " + t, t);
            }
            Input in = engine.getInput();
            Random random = new Random(42);
            PixelReader early = null;
            PixelReader later = null;
            double secondsPlayed = 0;
            try {
                engine.render(gc);                     // title screen
                in.press(KeyCode.ENTER);
                engine.tick(FRAME);                    // starts the game: your reset()
                in.release(KeyCode.ENTER);
                for (int frame = 0; frame < FRAMES; frame++) {
                    secondsPlayed = frame * FRAME;
                    if (engine.getState() == GameState.GAME_OVER) {
                        in.releaseAll();
                        in.press(KeyCode.ENTER);       // play again
                    } else if (frame % 30 == 0) {
                        in.releaseAll();
                        in.press(KEYS[(frame / 30) % KEYS.length]);
                        in.pressMouse(random.nextDouble() * Game.WIDTH, random.nextDouble() * Game.HEIGHT);
                        in.releaseMouse(in.getMouseX(), in.getMouseY());
                    }
                    engine.tick(FRAME);                // your update()
                    engine.render(gc);                 // your render()
                    if (frame == 30) {
                        early = canvas.snapshot(null, null).getPixelReader();
                    } else if (frame == 300) {
                        later = canvas.snapshot(null, null).getPixelReader();
                    }
                }
            } catch (Throwable t) {
                StackTraceElement where = null;
                for (StackTraceElement e : t.getStackTrace()) {
                    if (e.getClassName().startsWith("game.") && !e.getClassName().startsWith("game.engine.")) {
                        where = e;
                        break;
                    }
                }
                throw new AssertionError(String.format("Your game crashed after %.1f seconds of play: %s%s",
                        secondsPlayed, t, where == null ? "" : "  at " + where), t);
            }
            return new Play(early, later);
        }, 60);
    }

    @Test
    @DisplayName("the game has its own title (not \"My Game\")")
    void titleIsYourOwn() {
        String title = new MyGame().getTitle();
        assertNotNull(title, "getTitle() returned null.");
        assertFalse(title.isBlank(), "getTitle() is blank. Give your game a name.");
        assertNotEquals("my game", title.trim().toLowerCase(), "Give your game its own name in MyGame.getTitle().");
    }

    @Test
    @DisplayName("10 seconds of play with keys and mouse - no crash")
    void playsWithoutCrashing() throws Exception {
        Play p = play();
        assertNotNull(p.early());
        assertNotNull(p.later());
    }

    @Test
    @DisplayName("something on the screen moves or changes while playing")
    void pictureChanges() throws Exception {
        Play p = play();
        int changed = 0;
        for (int x = 0; x < Game.WIDTH; x += 2) {
            for (int y = 0; y < Game.HEIGHT; y += 2) {
                if (p.early().getArgb(x, y) != p.later().getArgb(x, y)) {
                    changed++;
                }
            }
        }
        assertTrue(changed > 50, "Your game looked the same after 0.5 seconds and after 5 seconds of play "
                + "(while the test held arrow keys, WASD, SPACE and clicked). Make something move or change in update(), "
                + "and draw it in render().");
    }

    @Test
    @DisplayName("the title screen and game-over screen draw without crashing")
    void screensDraw() throws Exception {
        FxTestSupport.onFx(() -> {
            Canvas canvas = new Canvas(Game.WIDTH, Game.HEIGHT);
            GraphicsContext gc = canvas.getGraphicsContext2D();
            MyGame game = new MyGame();
            try {
                game.drawTitleScreen(gc);
                game.startNewGame();
                game.render(gc);
                game.drawGameOverScreen(gc);
            } catch (Throwable t) {
                throw new AssertionError("Drawing your title / game / game-over screen crashed: " + t, t);
            }
            return null;
        }, 20);
    }
}
