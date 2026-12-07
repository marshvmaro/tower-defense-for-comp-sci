package game.engine;

import java.util.HashSet;
import java.util.Set;

import javafx.scene.input.KeyCode;

/**
 * The keyboard and mouse, as your game sees them this frame.
 *
 * Two kinds of questions:
 *   isDown(KeyCode.LEFT)        true EVERY frame while the key is held   -> moving, aiming
 *   wasPressed(KeyCode.SPACE)   true only on the ONE frame it went down  -> jumping, shooting once
 *
 * Several keys in one call means "any of these":  isDown(KeyCode.LEFT, KeyCode.A)
 *
 * The framework calls press(), release(), moveMouse() ... for you. Your tests can call them too,
 * to pretend a key is held (see game/example/BasketTest.java).
 *
 * Framework file - you don't need to change it.
 */
public class Input {

    private final Set<KeyCode> down = new HashSet<>();
    private final Set<KeyCode> pressedThisFrame = new HashSet<>();
    private double mouseX;
    private double mouseY;
    private boolean mouseDown;
    private boolean clickedThisFrame;

    // ------------------------------------------------------------ keyboard

    /** True while ANY of the keys is held down. */
    public boolean isDown(KeyCode... keys) {
        for (KeyCode k : keys) {
            if (down.contains(k)) {
                return true;
            }
        }
        return false;
    }

    /** True only on the frame ANY of the keys went down (holding it doesn't repeat). */
    public boolean wasPressed(KeyCode... keys) {
        for (KeyCode k : keys) {
            if (pressedThisFrame.contains(k)) {
                return true;
            }
        }
        return false;
    }

    /** -1 for LEFT or A, +1 for RIGHT or D, 0 for neither (or both). Handy: x += SPEED * horizontal() * seconds. */
    public int horizontal() {
        int dir = 0;
        if (isDown(KeyCode.LEFT, KeyCode.A)) {
            dir--;
        }
        if (isDown(KeyCode.RIGHT, KeyCode.D)) {
            dir++;
        }
        return dir;
    }

    /** -1 for UP or W, +1 for DOWN or S, 0 for neither (or both). Remember: y grows DOWN. */
    public int vertical() {
        int dir = 0;
        if (isDown(KeyCode.UP, KeyCode.W)) {
            dir--;
        }
        if (isDown(KeyCode.DOWN, KeyCode.S)) {
            dir++;
        }
        return dir;
    }

    // ------------------------------------------------------------ mouse

    public double getMouseX() {
        return mouseX;
    }

    public double getMouseY() {
        return mouseY;
    }

    /** True while a mouse button is held. */
    public boolean isMouseDown() {
        return mouseDown;
    }

    /** True only on the frame the mouse button went down. */
    public boolean wasClicked() {
        return clickedThisFrame;
    }

    // ------------------------------------------------------------ called by the framework (and by tests)

    public void press(KeyCode key) {
        if (down.add(key)) {
            pressedThisFrame.add(key);
        }
    }

    public void release(KeyCode key) {
        down.remove(key);
    }

    public void moveMouse(double x, double y) {
        mouseX = x;
        mouseY = y;
    }

    public void pressMouse(double x, double y) {
        moveMouse(x, y);
        if (!mouseDown) {
            clickedThisFrame = true;
        }
        mouseDown = true;
    }

    public void releaseMouse(double x, double y) {
        moveMouse(x, y);
        mouseDown = false;
    }

    /** Lets go of every key and the mouse button. */
    public void releaseAll() {
        down.clear();
        mouseDown = false;
    }

    /** Forgets this frame's "just pressed" keys and clicks. The framework calls this after every frame. */
    public void endFrame() {
        pressedThisFrame.clear();
        clickedThisFrame = false;
    }
}
