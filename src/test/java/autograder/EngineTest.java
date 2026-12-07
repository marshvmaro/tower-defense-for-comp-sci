package autograder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import game.engine.Game;
import game.engine.GameEngine;
import game.engine.GameObject;
import game.engine.GameState;
import game.engine.Input;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

/**
 * Checks that the framework (the game.engine package) still works.
 * If one of these fails, a framework file was changed - undo that change.
 */
@DisplayName("The framework still works")
class EngineTest {

    private static final double FRAME = 1.0 / 60;
    private static final String HINT = " (Framework files in game/engine should not be changed - undo your change there.)";

    /** A tiny game for testing the framework. */
    static class CounterGame extends Game {
        int resets;
        int updates;
        boolean loseNow;

        @Override
        public String getTitle() {
            return "Counter";
        }

        @Override
        public void reset() {
            resets++;
            loseNow = false;
        }

        @Override
        public void update(double seconds, Input input) {
            updates++;
            addScore(1);
            if (loseNow) {
                gameOver();
            }
        }

        @Override
        public void render(GraphicsContext gc) {
        }
    }

    static class Box extends GameObject {
        Box(double x, double y, double w, double h) {
            super(x, y, w, h);
        }

        @Override
        public void render(GraphicsContext gc) {
        }
    }

    private static void tap(GameEngine engine, KeyCode key) {
        engine.getInput().press(key);
        engine.tick(FRAME);
        engine.getInput().release(key);
    }

    @Test
    @DisplayName("title screen -> ENTER -> playing, and update runs every frame")
    void titleThenPlaying() {
        CounterGame game = new CounterGame();
        GameEngine engine = new GameEngine(game);
        assertEquals(GameState.TITLE, engine.getState(), "The game should start on the title screen." + HINT);
        engine.tick(FRAME);
        assertEquals(0, game.updates, "update() should not run on the title screen." + HINT);
        tap(engine, KeyCode.ENTER);
        assertEquals(GameState.PLAYING, engine.getState(), "ENTER should start the game." + HINT);
        assertEquals(1, game.resets, "Starting a game should call reset() once." + HINT);
        engine.tick(FRAME);
        engine.tick(FRAME);
        assertEquals(2, game.updates, "update() should run once per frame while playing." + HINT);
    }

    @Test
    @DisplayName("P pauses and un-pauses")
    void pause() {
        CounterGame game = new CounterGame();
        GameEngine engine = new GameEngine(game);
        tap(engine, KeyCode.SPACE);
        tap(engine, KeyCode.P);
        assertEquals(GameState.PAUSED, engine.getState(), "P should pause." + HINT);
        int before = game.updates;
        engine.tick(FRAME);
        assertEquals(before, game.updates, "update() should not run while paused." + HINT);
        tap(engine, KeyCode.P);
        assertEquals(GameState.PLAYING, engine.getState(), "P again should un-pause." + HINT);
    }

    @Test
    @DisplayName("gameOver() -> game-over screen; ENTER plays again with score 0; ESC goes to the title")
    void gameOverAndRestart() {
        CounterGame game = new CounterGame();
        GameEngine engine = new GameEngine(game);
        tap(engine, KeyCode.ENTER);
        engine.tick(FRAME);
        game.loseNow = true;
        engine.tick(FRAME);
        assertEquals(GameState.GAME_OVER, engine.getState(), "gameOver() should show the game-over screen." + HINT);
        assertTrue(game.getHighScore() > 0, "The high score should be kept." + HINT);
        tap(engine, KeyCode.ENTER);
        assertEquals(GameState.PLAYING, engine.getState(), "ENTER on game over should play again." + HINT);
        assertEquals(0, game.getScore(), "A new game should start with score 0." + HINT);
        assertEquals(2, game.resets, "A new game should call reset() again." + HINT);
        game.loseNow = true;
        engine.tick(FRAME);
        tap(engine, KeyCode.ESCAPE);
        assertEquals(GameState.TITLE, engine.getState(), "ESC on game over should go to the title screen." + HINT);
    }

    @Test
    @DisplayName("Input: isDown, wasPressed (one frame only), horizontal, vertical, mouse")
    void input() {
        Input in = new Input();
        in.press(KeyCode.LEFT);
        assertTrue(in.isDown(KeyCode.LEFT) && in.wasPressed(KeyCode.LEFT), "press() should make the key down and pressed." + HINT);
        assertEquals(-1, in.horizontal(), HINT);
        in.endFrame();
        assertTrue(in.isDown(KeyCode.LEFT), "A held key stays down." + HINT);
        assertFalse(in.wasPressed(KeyCode.LEFT), "wasPressed is true for one frame only." + HINT);
        in.press(KeyCode.W);
        assertEquals(-1, in.vertical(), HINT);
        in.release(KeyCode.LEFT);
        assertEquals(0, in.horizontal(), HINT);
        in.pressMouse(30, 40);
        assertTrue(in.wasClicked() && in.isMouseDown(), HINT);
        assertEquals(30, in.getMouseX(), 1e-9, HINT);
        assertEquals(40, in.getMouseY(), 1e-9, HINT);
        in.endFrame();
        assertFalse(in.wasClicked(), HINT);
    }

    @Test
    @DisplayName("GameObject: move, intersects, contains, keepInside, isOffScreen, destroy")
    void gameObject() {
        Box a = new Box(0, 0, 10, 10);
        a.setVelocity(100, -50);
        a.move(0.5);
        assertEquals(50, a.getX(), 1e-9, "move: x += vx * seconds." + HINT);
        assertEquals(-25, a.getY(), 1e-9, "move: y += vy * seconds." + HINT);
        Box b = new Box(0, 0, 10, 10);
        Box c = new Box(5, 5, 10, 10);
        Box d = new Box(10, 0, 10, 10);
        assertTrue(b.intersects(c) && c.intersects(b), "Overlapping boxes intersect." + HINT);
        assertFalse(b.intersects(d), "Boxes that only touch edges don't intersect." + HINT);
        assertTrue(b.contains(5, 5) && !b.contains(10, 5), HINT);
        Box e = new Box(-20, 700, 30, 30);
        e.keepInside(800, 600);
        assertEquals(0, e.getX(), 1e-9, HINT);
        assertEquals(570, e.getY(), 1e-9, HINT);
        assertTrue(new Box(-50, 0, 10, 10).isOffScreen(800, 600) && !b.isOffScreen(800, 600), HINT);
        assertTrue(b.isAlive(), HINT);
        b.destroy();
        assertFalse(b.isAlive(), HINT);
    }
}
