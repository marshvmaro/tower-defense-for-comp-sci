package game;

/**
 * YOUR tests for YOUR game's logic. The autograder needs at least 3 passing tests in this
 * package (src/test/java/game). You can make more test classes here too, like PlayerTest.java.
 *
 * Good things to test (no window needed):
 *   - an object moves the right distance:      speed * seconds
 *   - the player can't leave the screen:       keepInside
 *   - touching something does the right thing: score goes up, a life is lost, an item disappears
 *   - the game ends when it should:            isGameOver()
 *
 * Pretend keys are held with an Input object:
 *     Input input = new Input();
 *     input.press(KeyCode.RIGHT);
 *     player.update(0.5, input);
 *
 * See src/test/java/game/example/ for tests of the sample game. A test looks like this:
 *
 *     @Test
 *     void playerMovesRight() {
 *         Player player = new Player(100, 100);
 *         Input input = new Input();
 *         input.press(KeyCode.RIGHT);
 *         player.update(1.0, input);
 *         assertEquals(100 + Player.SPEED, player.getX(), 0.001);
 *     }
 *
 * You'll need imports like:
 *     import static org.junit.jupiter.api.Assertions.assertEquals;
 *     import org.junit.jupiter.api.Test;
 *     import game.engine.Input;
 *     import javafx.scene.input.KeyCode;
 *
 * Run them with the beaker icon (Testing) on the left side of VS Code.
 */
class MyGameTest {

    // TODO: write at least 3 tests here (or in other test classes in this package).

}
