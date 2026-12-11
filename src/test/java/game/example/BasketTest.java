package game.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import game.engine.Game;
import game.engine.Input;
import javafx.scene.input.KeyCode;

/** Example tests for the sample game. Your own tests go in src/test/java/game/MyGameTest.java. */
class BasketTest {

    @Test
    void movesRightWhileRightIsHeld() {
        Basket basket = new Basket();
        Input input = new Input();
        input.press(KeyCode.RIGHT);               // pretend the player holds RIGHT
        double startX = basket.getX();

        basket.update(0.5, input);                // half a second

        assertEquals(startX + Basket.SPEED * 0.5, basket.getX(), 0.001);
    }

    @Test
    void staysStillWithNoKeys() {
        Basket basket = new Basket();
        double startX = basket.getX();
        basket.update(1.0, new Input());
        assertEquals(startX, basket.getX(), 0.001);
    }

    @Test
    void cannotLeaveTheLeftEdge() {
        Basket basket = new Basket();
        Input input = new Input();
        input.press(KeyCode.A);
        basket.update(10, input);                 // long enough to go far past the edge
        assertEquals(0, basket.getX(), 0.001);
    }

    @Test
    void cannotLeaveTheRightEdge() {
        Basket basket = new Basket();
        Input input = new Input();
        input.press(KeyCode.D);
        basket.update(10, input);
        assertEquals(Game.WIDTH - Basket.WIDTH, basket.getX(), 0.001);
    }
}
